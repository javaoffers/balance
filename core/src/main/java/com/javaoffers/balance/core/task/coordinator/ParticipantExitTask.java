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
        Command lastCommon = coordinatorMetaInfo.getLastBroadcastCommand();
        Set<String> lastParticipants = new HashSet<>(coordinatorMetaInfo.getLastPartitionsDesignation().values());
        if(onlineParticipantIds.isEmpty()){
            //即使不在running阶段，也要做一次fail通知，因为所有的参与者都下线了. 作业永远不可能成功. 要主动提示一下.
            //避免作业永远不执行，且得不到通知.
            balanceServer.work(new FinishBroadcastTask(balanceServer, Command.FAIL_RUNNING_WORK_DONE));
            balanceServer.work(new ConsistencyCheckTask(balanceServer, "FAIL_RUNNING_WORK_DONE"));
            return;
        } else if(lastCommon.isRunning()){
            //在运行的过程中，如果没有参与者了。则执行一次失败。整个任务将不会成功了.
            if(lastParticipants.isEmpty()){
                balanceServer.work(new FinishBroadcastTask(balanceServer, Command.FAIL_RUNNING_WORK_DONE));
                balanceServer.work(new ConsistencyCheckTask(balanceServer, "FAIL_RUNNING_WORK_DONE"));
                return;
            }else{
                //在运行的过程中。还有剩余的参与者是否全部已经完成了。如果完成了，则开始进行完成操作并尝试补偿操作如果需要.
                boolean done = true;
                for(String lastParticipantId: lastParticipants){
                    done = done && onlineParticipantIds.get(lastParticipantId) == RUNNING_WORK_DONE;
                }
                //如果整个流程结束了。调用调用一下done方法。完成整个调度.
                if(done){
                    balanceServer.work(new FinishBroadcastTask(balanceServer, FINISH_RUNNING_WORK_DONE));
                }
            }
        }
        //决定是否需要重新分片.
        balanceServer.work(new DecideTask(balanceServer,"ParticipantExitTask"));

    }
}
