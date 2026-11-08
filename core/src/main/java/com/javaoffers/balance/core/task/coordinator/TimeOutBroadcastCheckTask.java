package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * desc.
 * After the coordinator finishes broadcasting, start the timeout check.
 * You need to wait for all participants to respond successfully. Otherwise, it will be rebroadcast.
 * @author cao ming jie create by 2026/6/23
 */
public class TimeOutBroadcastCheckTask extends CoordinatorTask {

    public static final int WAITE_SECOND_30 = 30;

    //5分钟超时，会检查集群的一致性情况。
    public static final int TIME_OUT_C = 10;

    /**
     * Expect the commands participants will respond to.
     * PENDING_DONE、SHARDING_DONE、RUNNING_STARTED.
     */
    private Command command;

    /**
     * coordinator broadcast seq
     */
    private long seq;

    public TimeOutBroadcastCheckTask(AbstractBalanceServer balanceServer, Command command, long seq) {
        super(balanceServer);
        this.command = command;
        this.seq = seq;
    }

    @Override
    public void work() {

        AbstractBalanceServer balanceServer = getBalanceServer();
        //I t's outdated. it mean timeout task is expire time.
        // because there is new pending task or sharding had broadcasted
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Command lastBroadcastCommand = coordinatorMetaInfo.getLastBroadcastCommand();
        Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
        System.out.println("TimeOutBroadcastCheckTask : run old"
                + this.seq+": new "+ balanceServer.getSeq()+", lastBroadcastCommand :"
                +lastBroadcastCommand+ ", onlineParticipantIds : "+ GsonUtils.gson.toJson(onlineParticipantIds));
        if(this.seq != balanceServer.getSeq()
                || lastBroadcastCommand == Command.FINISH_SHARDING
                || lastBroadcastCommand == Command.FINISH_RUNNING_STARTED
                || lastBroadcastCommand == Command.SKIP_TIME_OUT_CHECK) {
            return;
        }

        Command expectCommand = lastBroadcastCommand.expectCommand();
        Set<String> lastBroadcastPartitionIds = coordinatorMetaInfo.getLastBroadcastPartitionIds();

        for(String pId : lastBroadcastPartitionIds){
            Command command = onlineParticipantIds.get(pId);

            if(command != expectCommand){
                balanceServer.work(new PendingBroadcastTask(balanceServer,"TimeOutBroadcastCheckTask"));
                if(balanceServer.addTimeOutCount() % TIME_OUT_C == 0){
                    balanceServer.work(new ConsistencyCheckTask(balanceServer,"TimeOutBroadcastCheckTask"));
                }
                break;
            }
        }
    }
}
