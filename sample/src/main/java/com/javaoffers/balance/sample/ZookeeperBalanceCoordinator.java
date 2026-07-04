package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.BalanceCoordinator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ZookeeperBalanceCoordinator
 */
public class ZookeeperBalanceCoordinator extends BalanceCoordinator {
    @Override
    public Map<String, List<Integer>> sharding(int shardingNum, Map<Integer, String> lastPartitionsDesignation, Set<String> onlineParticipant) {

        return Collections.emptyMap();
    }
}
