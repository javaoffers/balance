package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class BalanceCoordinator implements Coordinator<AbstractBalanceServer> {



    @Override
    public synchronized void shardingBroadcast(AbstractBalanceServer balanceServer) {
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Set<String> onlineParticipant = coordinatorMetaInfo.getOnlineParticipantIds().keySet();
        Map<String, List<Integer>> sharding = sharding(lastPartitionsDesignation, onlineParticipant);
        BroadcastInfo broadcastInfo = new BroadcastInfo(sharding, Command.SHARDING, balanceServer.getNextSeq());
        coordinatorMetaInfo.synLastBroadcastMetaInfo(broadcastInfo);
        //广播出去
        balanceServer.updateCoordinator(broadcastInfo.toString());
    }

    @Override
    public void pendingBroadcast(AbstractBalanceServer balanceServer) {

    }

    @Override
    public void runningBroadcast(AbstractBalanceServer balanceServer) {

    }

    /**
     *  SHARDING FUNCTIONALITY
     * @param lastPartitionsDesignation oldDesignation
     * @param onlineParticipant cur online participant
     * @return sharding result
     */
    abstract Map<String, List<Integer>> sharding(Map<Integer, String> lastPartitionsDesignation, Set<String> onlineParticipant);
}