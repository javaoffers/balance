package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * desc.
 * After the coordinator finishes broadcasting, start the timeout check.
 * You need to wait for all participants to respond successfully. Otherwise, it will be rebroadcast.
 * @author cao ming jie create by 2026/6/23
 */
public class TimeOutBroadcastCheckTask extends BalanceTask {

    public static final int WAITE_SECOND_30 = 30;
    private Command command;
    private long seq;
    public TimeOutBroadcastCheckTask(AbstractBalanceServer balanceServer, Command command, long seq) {
        super(balanceServer);
        this.command = command;
        this.seq = seq;
    }

    @Override
    public void run() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        Role role = balanceServer.getRole();
        //I t's outdated. it mean timeout task is expire time.
        // because there is new pending task or sharding had broadcasted
        if(role != Role.COORDINATOR || this.seq != balanceServer.getSeq()){
            return;
        }

        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Command lastBroadcastCommand = coordinatorMetaInfo.getLastBroadcastCommand();
        //It's outdated
        if(this.command != lastBroadcastCommand){
            return;
        }

        Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        List<String> partitionsIdList = new ArrayList<>(lastPartitionsDesignation.values());
        for(String pId : partitionsIdList){
            Command command = onlineParticipantIds.get(pId);
            if(command != lastBroadcastCommand){
                balanceServer.work(new PendingBroadcastTask(balanceServer));
                break;
            }
        }
    }
}
