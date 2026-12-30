package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * desc.
 * This task usually occurs when the service has just started, or when new participants join or leave.
 * An assessment will be conducted to determine whether re-sharding is needed.
 * decide to broadcast
 *
 * @author cao ming jie create by 2026/6/29
 */
public class DecideTask extends CoordinatorTask {
    private String from;

    public DecideTask(AbstractBalanceServer balanceServer, String from) {
        super(balanceServer);
        this.from = from;
    }

    @Override
    public void work() {
        System.out.println(from + "开始 Decide : "+ getBalanceServer().getBalanceServerConfiguration().getCoordinatorId());

        AbstractBalanceServer balanceServer = getBalanceServer();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
        //当前指定的分片数， 如果是负数，则不需要判断直接走re-pending即可
        int shardingNum = balanceServer.getBalanceServerConfiguration().getShardingNum();

        //检查当前的job的参与者个数所负责的总分片数
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Set<Integer> lastShardingIds = lastPartitionsDesignation.keySet();
        int shardingNumOfDesi =  lastShardingIds.size() + coordinatorMetaInfo.getLastFailShardingIds().size();
        if(shardingNumOfDesi != shardingNum) {
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-1-ShardingNumChanged"));
            return;
        }

        //判断是否有机器下线，这个是最近一次广播分片的完整备份数据
        Set<String> lastBroadcastPartitionIds = coordinatorMetaInfo.getLastBroadcastPartitionIds();
        //当前在线的分片数据
        Set<String> onlinePartitionsDesignation = new HashSet<>(lastPartitionsDesignation.values());
        if(lastBroadcastPartitionIds.size() != onlinePartitionsDesignation.size()) {
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-1-PartitionNumChanged"));
            return;
        }

        //如果分片id存在缺失。即参与下线的时候也会删除与之关联的分片id。
        //极端情况：刚好在配置中心更改了shardingNUm的数量和下线了最右分片的参与者，
        // 剩下参与者和刚刚更改的shardingNum刚好匹配，这种场景也不用pending。
        for(int i=0; i<shardingNumOfDesi; i++) {
            if(!lastShardingIds.contains(i)) {
                balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-1-ShardingNumChanged"));
                return;
            }
        }
        //当前执行job的参与者个数
        long allWorkNum = onlineParticipantIds.size();
        long workingNum = onlineParticipantIds.values().stream().filter(command -> command != Command.NODE).count();
        //分片数量和参与者数量保持一致，不需要pending. 要避免多余的参与者导致分片。
        long remainingShardingNum = shardingNum - workingNum; //每个参与者分一个，是否存在剩余.
        long willShardingNum = allWorkNum - workingNum; //是否存在多余的参与者.
        //有多余的参与者可以扩容使用.
        if(willShardingNum > 0 && remainingShardingNum > 0){
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-"+shardingNum));
            return;
        }

    }
}
