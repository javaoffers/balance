package com.javaoffers.balance.support.zk;

import com.javaoffers.balance.core.BalanceCoordinator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ZookeeperBalanceCoordinator
 */
public class ZookeeperBalanceCoordinator extends BalanceCoordinator {
    @Override
    public Map<String, List<Integer>> sharding(int shardingNum, Map<Integer, String> lastPartitionsDesignation, Set<String> onlineParticipant) {
        HashMap<String, List<Integer>> sharding = new HashMap<>();
        List<String> onlineParticipantList = new ArrayList<>(onlineParticipant);

        if(shardingNum < 0){
            shardingNum = onlineParticipantList.size() * shardingNum * -1;
        }

        for(int i=0; i<shardingNum; i++){
            //onlineParticipant 不会为空.
            String parId = onlineParticipantList.get(i % onlineParticipantList.size());
            sharding.putIfAbsent(parId, new ArrayList<>());
            sharding.get(parId).add(i);
        }

        return sharding;
    }




}
