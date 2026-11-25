package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.ParticipantAckInfo;

import java.util.List;

/**
 * If a failure occurs, it should be recorded.
 */
public class RunningWorkFailCheckTask extends CoordinatorTask {

    private ParticipantAckInfo participantAckInfo;

    public RunningWorkFailCheckTask(AbstractBalanceServer balanceServer, ParticipantAckInfo participantAckInfo) {
        super(balanceServer);
        this.participantAckInfo = participantAckInfo;
    }

    @Override
    void work() {
        List<Integer> failShardingNums = this.participantAckInfo.getFailShardingNums();
        if(!failShardingNums.isEmpty()){
            for(Integer shardingId : failShardingNums){
                this.getBalanceServer().getCoordinatorMetaInfo().addLastFailShardingId(shardingId, this.participantAckInfo.getParticipantId());
            }
        }
    }
}
