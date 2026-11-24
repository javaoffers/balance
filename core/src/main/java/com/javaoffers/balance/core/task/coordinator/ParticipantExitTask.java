package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.ParticipantAckInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.spi.Command;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.javaoffers.balance.spi.Command.*;

/**
 * desc.
 * when participant exit it will exc
 * @author cao ming jie create by 2026/6/29
 */
public class ParticipantExitTask extends CoordinatorTask {
    private ParticipantAckInfo participantAckInfo;
    public ParticipantExitTask(AbstractBalanceServer balanceServer, ParticipantAckInfo participantAckInfo) {
        super(balanceServer);
        this.participantAckInfo = participantAckInfo;
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        String participantId = this.participantAckInfo.getParticipantId();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        coordinatorMetaInfo.removeOnlineParticipantId(participantId);
        Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
        if(onlineParticipantIds.isEmpty()){
            balanceServer.work(new FinishBroadcastTask(balanceServer, Command.FAIL_RUNNING_WORK_DONE));
            balanceServer.work(new ConsistencyCheckTask(balanceServer, "FAIL_RUNNING_WORK_DONE"));
        }else{
            Set<String> lastParticipants = new HashSet<>(coordinatorMetaInfo.getLastPartitionsDesignation().values());
            boolean done = true;
            for(String lastParticipantId: lastParticipants){
                done = done && onlineParticipantIds.get(lastParticipantId) == RUNNING_WORK_DONE;
            }
            //如果整个流程结束了。调用调用一下done方法。完成整个调度.
            if(done){
                balanceServer.work(new FinishBroadcastTask(balanceServer, FINISH_RUNNING_WORK_DONE));
            }
            balanceServer.work(new DecideTask(balanceServer,"ParticipantExitTask"));
        }

    }
}
