package com.javaoffers.balance.core;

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
import java.util.stream.Collectors;

/**
 * Implementing sharding logic for subclasses.
 */
public abstract class BalanceCoordinator implements Coordinator<AbstractBalanceServer> {

    private static final Logger log = LoggerFactory.getLogger(BalanceCoordinator.class);

    @Override
    public synchronized void shardingBroadcast(AbstractBalanceServer balanceServer) {
        int shardingNum = balanceServer.getBalanceServerConfiguration().getShardingNum();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Set<String> onlineParticipant = coordinatorMetaInfo.getOnlineParticipantIds().keySet();
        Map<String, List<Integer>> sharding = sharding(shardingNum, lastPartitionsDesignation, onlineParticipant);
        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),
                sharding, Command.SHARDING, balanceServer.getNextSeq());
        coordinatorMetaInfo.synLastBroadcastMetaInfo(broadcastInfo);
        log.info("sharding info : {}", broadcastInfo);
        //Broadcast it out
        balanceServer.updateCoordinator(broadcastInfo.toString());
    }

    @Override
    public void pendingBroadcast(AbstractBalanceServer balanceServer) {
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Collection<String> participantIds = new ArrayList<>(lastPartitionsDesignation.values());

        //At the first startup, there was no LastPartitionsDesignation
        if(participantIds.isEmpty()){
            participantIds = coordinatorMetaInfo.getOnlineParticipantIds().keySet();
        }

        HashMap<String, List<Integer>> pendingPars = new HashMap<>();
        for(String parId : participantIds){
            pendingPars.put(parId, Collections.EMPTY_LIST);
        }

        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),
                pendingPars, Command.PENDING, balanceServer.getNextSeq());
        coordinatorMetaInfo.synLastBroadcastMetaInfo(broadcastInfo);
        System.out.println("pending info : " + broadcastInfo);
        balanceServer.updateCoordinator(broadcastInfo.toString());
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
        log.info("running info : {}", broadcastInfo);
        balanceServer.updateCoordinator(broadcastInfo.toString());
    }

    /**
     *  SHARDING FUNCTIONALITY
     * @param lastPartitionsDesignation oldDesignation
     * @param onlineParticipant cur online participant
     * @return sharding result
     */
    public abstract Map<String, List<Integer>> sharding(int shardingNum,Map<Integer, String> lastPartitionsDesignation, Set<String> onlineParticipant);
}