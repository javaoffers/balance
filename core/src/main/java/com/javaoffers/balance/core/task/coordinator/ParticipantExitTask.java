package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.ParticipantAckInfo;
import com.javaoffers.balance.core.task.BalanceTask;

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
        balanceServer.work(new DecideTask(balanceServer,"ParticipantExitTask"));
    }
}
