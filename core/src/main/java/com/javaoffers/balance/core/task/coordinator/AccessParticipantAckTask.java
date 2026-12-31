package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.ParticipantAckInfo;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Map;

import static com.javaoffers.balance.spi.Command.LOW_SEQ;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/29
 */
public class AccessParticipantAckTask extends CoordinatorTask {

    private static final Logger log = LoggerFactory.getLogger(AccessParticipantAckTask.class);
    //response info of participant
    private ParticipantAckInfo participantAckInfo;

    public AccessParticipantAckTask(AbstractBalanceServer balanceServer, ParticipantAckInfo participantAckInfo) {
        super(balanceServer);
        this.participantAckInfo = participantAckInfo;
    }

    @Override
    public void work() {
        String coordinatorId = getBalanceServer().getBalanceServerConfiguration().getCoordinatorId();
        String remoteParticipantId = this.participantAckInfo.getParticipantId();
        System.out.println("AccessParticipantAckTask: 协调者"+coordinatorId+"接收参与者的ack : "
                + remoteParticipantId +" ack command : " + this.participantAckInfo.getCommand());

        AbstractBalanceServer balanceServer = getBalanceServer();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();

        //expire seq ,so ignore it
        if(this.participantAckInfo.getSeq() != balanceServer.getSeq()){
            return;
        }
        Command command = this.participantAckInfo.getCommand();
        //Update online data
        coordinatorMetaInfo.updateOnlineParticipantIds(remoteParticipantId, command);
        Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        Set<String>  lastPartitionIds = coordinatorMetaInfo.getLastBroadcastPartitionIds();
        System.out.println("AccessParticipantAckTask: lastPartitionsDesignation : "+ GsonUtils.toJson(new HashSet<>(lastPartitionsDesignation.values())));
        switch (command){
            case NODE:
                log.warn("一般只有在创建的时候才为NODE");
                break;
            case LOW_SEQ:
                //这里必须存在.
                long seq = Long.valueOf(this.participantAckInfo.getExtra().get(LOW_SEQ.name()));
                if(seq > balanceServer.getSeq()) {
                    balanceServer.casBroadcastSeq(seq + 256);
                    balanceServer.work(new PendingBroadcastTask(balanceServer,"LOW_SEQ"));
                }
                break;

            case PENDING_DONE:
                for(String parcId : lastPartitionIds){
                    if( onlineParticipantIds.get(parcId) != Command.PENDING_DONE){
                        return;
                    }
                }
                balanceServer.work(new ShardingBroadcastTask(balanceServer));
                break;

            case SHARDING_DONE:
                if(lastPartitionIds.contains(remoteParticipantId)){
                    for(String parcId : lastPartitionIds){
                        if( onlineParticipantIds.get(parcId) != Command.SHARDING_DONE){
                            return;
                        }
                    }
                    balanceServer.work(new FinishBroadcastTask(balanceServer, Command.FINISH_SHARDING));
                }
                break;

            case RUNNING_STARTED:
                if(lastPartitionIds.contains(remoteParticipantId)){
                    for(String parcId : lastPartitionIds){
                        if( onlineParticipantIds.get(parcId) != Command.RUNNING_STARTED){
                            return;
                        }
                    }
                    balanceServer.work(new FinishBroadcastTask(balanceServer, Command.FINISH_RUNNING_STARTED));
                }
                break;

            case WORKING:
                if(lastPartitionIds.contains(remoteParticipantId)){
                    //说明已经进入WaitWorkDoneTask了，没必要重复进入.
                    if(coordinatorMetaInfo.getLastBroadcastCommand() == Command.SKIP_TIME_OUT_CHECK){
                        break;
                    }
                    //进入WORKING 状态的只能是从PENDING-WORKING.
                    //协调者希望所有参与者进入pending。参与者首先会取消下次pending调度。
                    balanceServer.work(new FinishBroadcastTask(balanceServer, Command.SKIP_TIME_OUT_CHECK));
                    if(!balanceServer.isWaitingBalanceTasks(WaitWorkDoneTask.class)){
                        balanceServer.work(new WaitWorkDoneTask(balanceServer), TimeOutBroadcastCheckTask.WAITE_SECOND_30);
                    }
                }
                break;

            case RUNNING_WORK_DONE:
                if(lastPartitionsDesignation.values().contains(remoteParticipantId)){
                    balanceServer.work(new RunningWorkFailCheckTask(balanceServer, this.participantAckInfo));
                    for(String parcId : lastPartitionsDesignation.values()){
                        if(onlineParticipantIds.get(parcId).isRunning() && onlineParticipantIds.get(parcId) != Command.RUNNING_WORK_DONE){
                            return;
                        }
                    }
                    balanceServer.work(new FinishBroadcastTask(balanceServer, Command.FINISH_RUNNING_WORK_DONE));
                }
                break;

        }
    }
}
