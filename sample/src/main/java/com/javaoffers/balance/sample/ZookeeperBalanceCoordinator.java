package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.BalanceCoordinator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ZookeeperBalanceCoordinator
 */
public class ZookeeperBalanceCoordinator extends BalanceCoordinator {
    @Override
    public Map<String, List<Integer>> sharding(int shardingNum, Map<Integer, String> lastPartitionsDesignation, Set<String> onlineParticipant) {
        HashMap<String, List<Integer>> sharding = new HashMap<>();
        List<String> onlineParticipantList = new ArrayList<>(onlineParticipant);
        for(int i=0; i<shardingNum; i++){
             sharding.putIfAbsent(onlineParticipantList.get(i % onlineParticipantList.size()),
                     new ArrayList<>()).add(i);
        }

        return sharding;
    }
}
