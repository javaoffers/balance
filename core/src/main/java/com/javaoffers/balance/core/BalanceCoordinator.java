package com.javaoffers.balance.core;

import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implementing sharding logic for subclasses.
 */
public abstract class BalanceCoordinator implements Coordinator<AbstractBalanceServer> {

    private static final Logger log = LoggerFactory.getLogger(BalanceCoordinator.class);

    private Function<Broadcast,Broadcast> consumer = broadcastInfo -> broadcastInfo;

    @Override
    public synchronized void shardingBroadcast(AbstractBalanceServer balanceServer) {
        int shardingNum = balanceServer.getBalanceServerConfiguration().getShardingNum();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Set<String> onlineParticipant = coordinatorMetaInfo.getOnlineParticipantIds().keySet();
        if(onlineParticipant.isEmpty()){
            log.warn("没有发现协调者");
            return;
        }
        Map<String, List<Integer>> sharding = sharding(shardingNum, lastPartitionsDesignation, onlineParticipant);
        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),
                sharding, Command.SHARDING, balanceServer.getNextSeq());
        coordinatorMetaInfo.synLastBroadcastMetaInfo(broadcastInfo);
        log.info("sharding info : {}", broadcastInfo);
        //Broadcast it out;
        balanceServer.updateCoordinator(consumer.apply(broadcastInfo).toString());
    }

    @Override
    public void pendingBroadcast(AbstractBalanceServer balanceServer) {
        int shardingNum = balanceServer.getBalanceServerConfiguration().getShardingNum();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();

        Set<String> onlineParticipant = coordinatorMetaInfo.getOnlineParticipantIds().keySet();
        if(onlineParticipant.isEmpty()){
            log.warn("没有发现协调者");
            return;
        }
        //预备分片.
        Map<String, List<Integer>> sharding = sharding(shardingNum, lastPartitionsDesignation, onlineParticipant);

        //选定的机器
        Collection<String> participantIds = new ArrayList<>(sharding.keySet());
        HashMap<String, List<Integer>> pendingPars = new HashMap<>();
        for(String parId : participantIds){
            pendingPars.put(parId, Collections.EMPTY_LIST);
        }

        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),
                pendingPars, Command.PENDING, balanceServer.getNextSeq());
        coordinatorMetaInfo.synLastBroadcastMetaInfo(broadcastInfo);
        System.out.println("pending info : " + broadcastInfo);
        balanceServer.updateCoordinator(consumer.apply(broadcastInfo).toString());
    }

    @Override
    public void runningBroadcast(AbstractBalanceServer balanceServer) {
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Collection<String> participantIds = new ArrayList<>(lastPartitionsDesignation.values());
        HashMap<String, List<Integer>> pendingPars = new HashMap<>();
        for(String parId : participantIds) {
            pendingPars.put(parId, Collections.EMPTY_LIST);
        }
        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),
                pendingPars, Command.RUNNING, balanceServer.getNextSeq());
        coordinatorMetaInfo.setLastBroadcastCommand(Command.RUNNING);
        coordinatorMetaInfo.setLastBroadcastSeq(broadcastInfo.getSeq());
        coordinatorMetaInfo.setLastFailShardingIds(new HashMap<>());
        log.info("running info : {}", broadcastInfo);
        balanceServer.updateCoordinator(consumer.apply(broadcastInfo).toString());
    }

    @Override
    public void noAckBroadcast(AbstractBalanceServer balanceServer, Broadcast broadcastInfo) {
        //noAck 广播，不参与lastBroadcast. 属于一种特殊的广播. 不关心是否成功.
        balanceServer.updateCoordinator(consumer.apply(broadcastInfo).toString());
    }

    @Override
    public void finishRunning(AbstractBalanceServer balanceServer) {
        BalanceMetaInfo balanceMetaInfo = balanceServer.getBalanceServerConfiguration().getBalanceMetaInfo();
        balanceServer.casUpdateParticipantNameSpace(balanceServer.getParticipantNameSpace(), GsonUtils.toJson(balanceMetaInfo));
    }

    @Override
    public void failRunning(AbstractBalanceServer balanceServer) {
        log.error("all participant was failed");
        balanceServer.work(new ConsistencyCheckTask(balanceServer, "failRunning"));
    }

    //设置BroadcastInfoConsumer
    public void setBroadcastInfoConsumer(Function<Broadcast,Broadcast> consumer) {
        this.consumer = consumer;
    }

    /**
     *  SHARDING FUNCTIONALITY
     *  相同的参数，分片的结果应该是一样的.
     * @param lastPartitionsDesignation oldDesignation
     * @param onlineParticipant cur online participant
     * @return sharding result
     */
    public abstract Map<String, List<Integer>> sharding(int shardingNum,Map<Integer, String> lastPartitionsDesignation, Set<String> onlineParticipant);
}
