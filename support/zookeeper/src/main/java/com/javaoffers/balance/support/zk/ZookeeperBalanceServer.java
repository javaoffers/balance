package com.javaoffers.balance.support.zk;

import com.javaoffers.balance.core.*;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.core.task.RestartTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.listener.ParticipantListener;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.imps.CuratorFrameworkState;
import org.apache.curator.framework.recipes.cache.ChildData;
import org.apache.curator.framework.recipes.cache.NodeCache;
import org.apache.curator.framework.recipes.cache.PathChildrenCache;
import org.apache.curator.framework.state.ConnectionState;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.ZooDefs;
import org.apache.zookeeper.data.ACL;
import org.apache.zookeeper.data.Id;
import org.apache.zookeeper.data.Stat;
import org.apache.zookeeper.server.auth.DigestAuthenticationProvider;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ZookeeperBalanceServer extends AbstractBalanceServer {

    private CuratorFramework curatorFramework;

    private volatile String digest;

    private ArrayList<ACL> acls = new ArrayList<>();

    private volatile PathChildrenCache listenParticipants;

    private volatile NodeCache nodeCache;

    private volatile NodeCache rootCache;

    private AtomicInteger hookState = new AtomicInteger(0);

    public ZookeeperBalanceServer(String balanceServiceName, CuratorFramework curatorFramework,
                                  int shardingNum,
                                  String id,
                                  BalanceCoordinator balanceCoordinator,
                                  BalanceParticipant balanceParticipant) {
        super(new BalanceServerConfiguration(shardingNum,
                                             balanceServiceName,
                                             balanceServiceName, id, id,
                                             (CoordinatorListener) new CoordinatorListenerImpl(),
                                             (ParticipantListener) new ParticipantListenerImpl(),
                                             balanceCoordinator, balanceParticipant, 10));
        this.curatorFramework = curatorFramework;
        if (this.curatorFramework.getState() != CuratorFrameworkState.STARTED) {
            throw new IllegalArgumentException("CuratorFrameworkState is not started");
        }

        try {
            //
            this.digest = "host:" + id;;
            ACL digestAcl = new ACL(ZooDefs.Perms.ALL, new Id("digest",
                                                              DigestAuthenticationProvider.generateDigest(this.digest)));
            acls.add(digestAcl);

            // 规则2: 其他所有人（world:anyone）只有读权限
            acls.add(new ACL(ZooDefs.Perms.READ, ZooDefs.Ids.ANYONE_ID_UNSAFE));

            this.curatorFramework.getZookeeperClient().getZooKeeper().addAuthInfo("digest", this.digest.getBytes());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        this.curatorFramework.getConnectionStateListenable().addListener((cf, cs) -> {
            if (cs == ConnectionState.RECONNECTED) {
                try {
                    //重新连接是，新的会话对象要重新认证.
                    System.out.println("重新连接");
                    this.curatorFramework.getZookeeperClient().getZooKeeper().addAuthInfo("digest", this.digest.getBytes());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                if(ZookeeperBalanceServer.this.isStart()){
                    this.work(new RestartTask(this));
                }

            }
        });
    }

    @Override
    public long synMaxBroadcastSeq() {
        long seq = this.getSeq();
        try {
            List<String> allParticipantIds = this.curatorFramework.getChildren().forPath(this.getParticipantNameSpace());
            if (allParticipantIds == null || allParticipantIds.isEmpty()) {
                return seq;
            }
            for (String participantId : allParticipantIds) {
                byte[] bytes = this.curatorFramework.getData().forPath(this.getParticipantNameSpace() + "/" + participantId);
                if(bytes == null){
                    continue;
                }
                ParticipantMetaInfo participantMetaInfo = GsonUtils.gson.fromJson(new String(bytes), ParticipantMetaInfo.class);
                if(participantMetaInfo == null){
                    continue;
                }
                seq = Math.max(seq, participantMetaInfo.getSeq());
            }
            return seq;
        } catch (KeeperException.NoNodeException e) {
            return seq;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createBalanceNameSpace(String balanceId, String data) {
        try {
            if (!checkExists(balanceId)) {
                this.curatorFramework.create().creatingParentsIfNeeded()
                    .withMode(CreateMode.PERSISTENT)
                    .forPath(balanceId, data.getBytes());
            }
        } catch (KeeperException.NodeExistsException existsException) {

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void casUpdateBalanceNameSpace(String balanceId, String data) {
        casUpdateNameSpace(balanceId, data);
    }


    @Override
    public void casUpdateParticipantNameSpace(String participantSpace, String data) {
        casUpdateNameSpace(participantSpace, data);
    }

    @Override
    public void createParticipantNameSpace(String participantId) {
        try {
            if (!checkExists(participantId)) {
                this.curatorFramework.create().creatingParentsIfNeeded().forPath(participantId);
            }
        } catch (KeeperException.NodeExistsException existsException) {

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean createCoordinator(String coordinatorNameSpace, String data) {
        try {
            byte[] bytes = null;
            if (checkExists(coordinatorNameSpace) && (bytes = this.curatorFramework.getData().forPath(coordinatorNameSpace)) != null) {
                CoordinatorMetaInfo coordinatorMetaInfo = GsonUtils.gson.fromJson(new String(bytes), CoordinatorMetaInfo.class);
                if(coordinatorMetaInfo == null){
                    return false;
                }
                return coordinatorMetaInfo.getCoordinatorId().equalsIgnoreCase(this.getBalanceServerConfiguration().getCoordinatorId());
            }

            String s = this.curatorFramework.create().creatingParentsIfNeeded().withMode(CreateMode.EPHEMERAL)
                .withACL(this.acls).forPath(coordinatorNameSpace, data.getBytes());
            System.out.println("createCoordinator : " + s);
            return true;
        } catch (KeeperException.NodeExistsException existsException) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteCoordinator(String coordinatorId) {
        try {
            if (checkExists(coordinatorId)) {
                this.curatorFramework.delete().forPath(coordinatorId);
            }
            return true;
        } catch (KeeperException.NoNodeException noNodeException) {
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean updateCoordinator(String coordinatorNameSpace, String data) {
        System.out.println("广播数据："
                           + this.getBalanceServerConfiguration().getCoordinatorId()
                           + ":" + data);
        try {
            this.curatorFramework.setData().forPath(coordinatorNameSpace, data.getBytes());
            return true;
        } catch (KeeperException.NoNodeException
                 | KeeperException.NoAuthException noNodeException) {
            noNodeException.printStackTrace();
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String syncCoordinatorId() {
        byte[] bytes = null;
        try {
            bytes = this.curatorFramework.getData().forPath(this.getCoordinatorNameSpace());
        } catch (KeeperException.NoNodeException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (bytes != null && bytes.length > 0) {
            return new String(bytes);
        }
        return null;
    }

    @Override
    public boolean createParticipant(String participantId, String data) {
        try {
            if (!checkExists(participantId)) {
                this.curatorFramework.create().creatingParentsIfNeeded()
                    .withMode(CreateMode.EPHEMERAL).forPath(participantId, data.getBytes());
            }
            return true;
        } catch (KeeperException.NodeExistsException existsException) {
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteParticipant(String participantId) {
        try {
            if (checkExists(participantId)) {
                this.curatorFramework.delete().forPath(participantId);
            }
            return true;
        } catch (KeeperException.NoNodeException e) {
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean updateParticipant(String participantId, String data) {
        try {
            this.curatorFramework.setData().forPath(participantId, data.getBytes());
            return true;
        } catch (KeeperException.NoNodeException e) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String syncParticipantMetaInfo() {
        try {
            byte[] bytes = this.curatorFramework.getData().forPath(getParticipantId());
            if (bytes != null && bytes.length > 0) {
                return new String(bytes);
            }
        } catch (KeeperException.NoNodeException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public String syncParticipantMetaInfoById(String participantId) {
        try {
            byte[] bytes = this.curatorFramework.getData().forPath(this.getParticipantNameSpace() + "/" + participantId);
            if (bytes != null && bytes.length > 0) {
                return new String(bytes);
            }
        } catch (KeeperException.NoNodeException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public Set<String> syncParticipantIds() {
        List<String> parIds = null;
        try {
            parIds = this.curatorFramework.getChildren().forPath(this.getParticipantNameSpace());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (parIds != null && !parIds.isEmpty()) {
            return new HashSet<>(parIds);
        }
        return Collections.emptySet();
    }

    @Override
    public void listenerParticipant(ParticipantListener<?> participantListener) {
        final ParticipantListener<ParticipantAckInfo> participantListenerF = (ParticipantListener<ParticipantAckInfo>) participantListener;
        try {
            listenParticipants = new PathChildrenCache(curatorFramework, this.getParticipantNameSpace(), true);
            listenParticipants.getListenable().addListener((cf, event) -> {
                ChildData data = event.getData();
                if(data == null){
                    return;
                }
                byte[] bytes = data.getData();
                if(bytes == null){
                    return;
                }
                ParticipantAckInfo participantAckInfo = GsonUtils.gson.fromJson(new String(bytes), ParticipantAckInfo.class);

                switch (event.getType()) {
                    case CHILD_ADDED:
                        participantListenerF.create(participantAckInfo, ZookeeperBalanceServer.this);
                        break;
                    case CHILD_UPDATED:
                        participantListenerF.update(participantAckInfo, ZookeeperBalanceServer.this);
                        break;
                    case CHILD_REMOVED:
                        participantListenerF.delete(participantAckInfo, ZookeeperBalanceServer.this);
                        break;
                    default:
                        break;
                }
            });
            listenParticipants.start();
            if(this.hookState.compareAndSet(0, 1)){
                Runtime.getRuntime().addShutdownHook(new Thread(this::cleanAllListener));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void listenerCoordinator(CoordinatorListener<?> coordinatorListener) {
        final CoordinatorListenerImpl cl = (CoordinatorListenerImpl) coordinatorListener;
        nodeCache = new NodeCache(curatorFramework, this.getCoordinatorNameSpace(), false);
        nodeCache.getListenable().addListener(() -> {
            ChildData data = nodeCache.getCurrentData();
            if (data != null) {
                String info = new String(data.getData());
                if ("".equals(info)) {
                    cl.create(null, ZookeeperBalanceServer.this);
                    return;
                }
                BroadcastInfo broadcastInfo = GsonUtils.gson.fromJson(info, BroadcastInfo.class);
                cl.update(broadcastInfo, ZookeeperBalanceServer.this);

            } else {
                cl.delete(null, ZookeeperBalanceServer.this);
            }
        });
        try {
            nodeCache.start(false);
            if(hookState.compareAndSet(0, 1)){
                Runtime.getRuntime().addShutdownHook(new Thread(this::cleanAllListener));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void cleanAllListener() {
        System.out.println("========>cleanAllListener" + this.getBalanceServerConfiguration().getBalanceName());
        try {
            if(this.listenParticipants != null ){
                this.listenParticipants.close();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        try {
            if(this.nodeCache != null){
                this.nodeCache.close();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public boolean checkExists(String pathId) throws Exception {
        return this.curatorFramework.checkExists().forPath(pathId) != null;
    }

    @Override
    public void listenerServer() {
        BalanceServerConfiguration configuration = this.getBalanceServerConfiguration();
        AbstractServerListener listener = configuration.getBalanceServerListener();
        if(listener == null){
            return;
        }
        String balanceNameSpace = this.getBalanceNameSpace();
        rootCache = new NodeCache(curatorFramework, balanceNameSpace, false);
        rootCache.getListenable().addListener(() -> {
            ChildData data = rootCache.getCurrentData();
            if (data != null) {
                String info = new String(data.getData());
                if ("".equals(info)) {
                    return;
                }
                BalanceMetaInfo broadcastInfo = (BalanceMetaInfo)GsonUtils.gson.fromJson(info, listener.metaClass());
                listener.notify(broadcastInfo);
            }
        });
        try {
            rootCache.start(false);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void casUpdateNameSpace(String balanceId, String data) {
        try {
            Stat stat = new Stat();
            this.curatorFramework.getData().storingStatIn(stat).forPath(balanceId);
            int currentVersion = stat.getVersion();
            curatorFramework.setData()
                    .withVersion(currentVersion)
                    .forPath(balanceId, data.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
            if(e instanceof KeeperException.BadVersionException) {
                //ignore
                return;
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createFailDownNameSpace(String failDownNameSpace) {
        try {
            if (!checkExists(failDownNameSpace)) {
                this.curatorFramework.create().creatingParentsIfNeeded()
                    .withMode(CreateMode.PERSISTENT).forPath(failDownNameSpace);
            }
        } catch (KeeperException.NodeExistsException existsException) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean createFailDown(String failDownPID, String data) {
        try {
            if(data == null){
                data = "";
            }
            if (!checkExists(failDownPID)) {
                this.curatorFramework.create().withMode(CreateMode.EPHEMERAL).forPath(failDownPID, data.getBytes());
            }
            return true;
        } catch (Exception e) {
            //ignore
            System.out.println("error"+e.getMessage());
        }
        return false;
    }
}
