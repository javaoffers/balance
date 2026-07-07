package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.ParticipantAckInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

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
        System.out.println("开始 协调者ack : "+ getBalanceServer().getBalanceServerConfiguration().getCoordinatorId());

        AbstractBalanceServer balanceServer = getBalanceServer();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();

        //expire seq ,so ignore it
        if(this.participantAckInfo.getSeq() != balanceServer.getSeq()){
            return;
        }
        Command command = this.participantAckInfo.getCommand();
        coordinatorMetaInfo.updateOnlineParticipantIds(this.participantAckInfo.getParticipantId(), command);
        Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
        Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
        ;
        switch (command){
            case NODE:
                log.warn("一般只有在创建的时候才为NODE");
            case PENDING_DONE:
                for(String parcId : lastPartitionsDesignation.values()){
                    if(onlineParticipantIds.get(parcId) != Command.PENDING_DONE){
                        return;
                    }
                }
                balanceServer.work(new ShardingBroadcastTask(balanceServer));
                break;
            case SHARDING_DONE:
                for(String parcId : lastPartitionsDesignation.values()){
                    if(onlineParticipantIds.get(parcId) != Command.SHARDING_DONE){
                        return;
                    }
                }
                balanceServer.work(new RunningBroadcastTask(balanceServer));
                break;

            case RUNNING_DONE:
                for(String parcId : lastPartitionsDesignation.values()){
                    if(onlineParticipantIds.get(parcId) != Command.SHARDING_DONE){
                        return;
                    }
                }
                balanceServer.work(new FinishBroadcastTask(balanceServer));
                break;
            case LOW_SEQ:

        }
    }
}
