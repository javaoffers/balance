package com.javaoffers.balance.support.zk;

import com.javaoffers.balance.core.*;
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
import org.apache.zookeeper.ZooDefs;
import org.apache.zookeeper.data.ACL;
import org.apache.zookeeper.data.Id;

import java.io.IOException;
import java.util.*;

public class ZookeeperBalanceServer extends AbstractBalanceServer {

    private CuratorFramework curatorFramework;

    public ZookeeperBalanceServer(CuratorFramework curatorFramework,
                                  int shardingNum,
                                  String id,
                                  BalanceCoordinator balanceCoordinator,
                                  BalanceParticipant balanceParticipant) {
        super(new BalanceServerConfiguration(shardingNum, "ZookeeperBalanceServerSample",
                "ZookeeperBalanceServerSample", id, id,
                (CoordinatorListener) new CoordinatorListenerImpl(), (ParticipantListener) new ParticipantListenerImpl(), balanceCoordinator, balanceParticipant));
        this.curatorFramework = curatorFramework;
        if (this.curatorFramework.getState() != CuratorFrameworkState.STARTED) {
            throw new IllegalArgumentException("CuratorFrameworkState is not started");
        }
        this.curatorFramework.getConnectionStateListenable().addListener((cf, cs) -> {
            if (cs == ConnectionState.RECONNECTED) {
                ZookeeperBalanceServer.this.start();
            }
        });
        this.start();
    }

    public ZookeeperBalanceServer(CuratorFramework curatorFramework, BalanceServerConfiguration balanceServerConfiguration) {
        super(balanceServerConfiguration);
        this.curatorFramework = curatorFramework;
        if (this.curatorFramework.getState() != CuratorFrameworkState.STARTED) {
            throw new IllegalArgumentException("CuratorFrameworkState is not started");
        }
        this.curatorFramework.getConnectionStateListenable().addListener((cf, cs) -> {
            if (cs == ConnectionState.RECONNECTED) {
                ZookeeperBalanceServer.this.start();
            }
        });
        this.start();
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
                ParticipantMetaInfo participantMetaInfo = GsonUtils.gson.fromJson(new String(bytes), ParticipantMetaInfo.class);
                seq = Math.max(seq, participantMetaInfo.getSeq());
            }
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
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createParticipantNameSpace(String participantId) {
        try {
            if (!checkExists(participantId)) {
                this.curatorFramework.create().creatingParentsIfNeeded().withMode(CreateMode.EPHEMERAL).forPath(participantId);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean createCoordinator(String coordinatorId, String data) {
        try {
            if (!checkExists(coordinatorId)) {
                ArrayList<ACL> acls = new ArrayList<>();
                ACL digestAcl = new ACL(ZooDefs.Perms.ALL, new Id("digest", "host:" + coordinatorId));
                acls.add(digestAcl);

                // 规则2: 其他所有人（world:anyone）只有读权限
                acls.add(new ACL(ZooDefs.Perms.READ, ZooDefs.Ids.ANYONE_ID_UNSAFE));

                this.curatorFramework.create().creatingParentsIfNeeded().withMode(CreateMode.EPHEMERAL)
                        .withACL(acls).forPath(coordinatorId, data.getBytes());
            }
            return true;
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
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean updateCoordinator(String coordinatorId, String data) {
        try {
            this.curatorFramework.setData().forPath(coordinatorId, data.getBytes());
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String syncCoordinatorMetaInfo() {
        byte[] bytes = null;
        try {
            bytes = this.curatorFramework.getData().forPath(this.getCoordinatorNameSpace());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (bytes != null || bytes.length > 0) {
            return new String(bytes);
        }
        return null;
    }

    @Override
    public boolean createParticipant(String participantId, String data) {
        try {
            if (!checkExists(participantId)) {
                this.curatorFramework.create().creatingParentsIfNeeded().forPath(participantId, data.getBytes());
            }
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
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean updateParticipant(String participantId, String data) {
        try {
            this.curatorFramework.setData().forPath(participantId, data.getBytes());
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String syncParticipantMetaInfo() {
        try {
            byte[] bytes = this.curatorFramework.getData().forPath(getParticipantId());
            if (bytes != null || bytes.length > 0) {
                return new String(bytes);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public String syncParticipantMetaInfoById(String participantId) {
        try {
            byte[] bytes = this.curatorFramework.getData().forPath(this.getParticipantNameSpace() + "/" + participantId);
            if (bytes != null || bytes.length > 0) {
                return new String(bytes);
            }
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
            PathChildrenCache cache = new PathChildrenCache(curatorFramework, this.getParticipantNameSpace(), true);
            cache.getListenable().addListener((cf, event) -> {
                ChildData data = event.getData();
                byte[] bytes = data.getData();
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
            cache.start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    cache.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void listenerCoordinator(CoordinatorListener<?> coordinatorListener) {
        final CoordinatorListenerImpl cl = (CoordinatorListenerImpl) coordinatorListener;
        NodeCache nodeCache = new NodeCache(curatorFramework, "/path", true);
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
            nodeCache.start(true);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    nodeCache.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean checkExists(String pathId) throws Exception {
        return this.curatorFramework.checkExists().forPath(pathId) != null;
    }
}
