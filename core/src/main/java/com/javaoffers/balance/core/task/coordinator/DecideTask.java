package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;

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
        //当前指定的分片数
        int shardingNum = balanceServer.getBalanceServerConfiguration().getShardingNum();

        //检查当前的job的参与者个数所负责的总分片数
        Set<Integer> lastShardingIds = coordinatorMetaInfo.getLastPartitionsDesignation().keySet();
        if(lastShardingIds.size() != shardingNum) {
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-1-ShardingNumChanged"));
            return;
        }

        //如果分片id存在缺失。即参与下线的时候也会删除与之关联的分片id。
        //极端情况：刚好在配置中心更改了shardingNUm的数量和下线了最右分片的参与者，
        // 剩下参与者和刚刚更改的shardingNum刚好匹配，这种场景也不用pending。
        for(int i=0; i<shardingNum; i++) {
            if(!lastShardingIds.contains(i)) {
                balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-1-ShardingNumChanged"));
                return;
            }
        }
        //当前执行job的参与者个数
        long workingNum = onlineParticipantIds.values().stream().filter(command -> command != Command.NODE).count();
        //分片数量和参与者数量保持一致，不需要pending. 要避免多余的参与者导致分片。
        if(workingNum != shardingNum){
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-"+shardingNum));
            return;
        }

    }
}
