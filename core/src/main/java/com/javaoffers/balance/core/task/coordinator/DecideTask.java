package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;

import java.util.Map;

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
        int shardingNum = balanceServer.getBalanceServerConfiguration().getShardingNum();
        if(shardingNum == -1){
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-1"));
            return;
        }
        long count = onlineParticipantIds.values().stream().filter(command -> command != Command.NODE).count();
        if(count<shardingNum){
            balanceServer.work(new PendingBroadcastTask(balanceServer,"DecideTask-"+shardingNum));
            return;
        }

    }
}
