package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/26
 */
public class NewAddParticipantTask extends CoordinatorTask {
    private String participantId;
    public NewAddParticipantTask(AbstractBalanceServer balanceServer,String participantId) {
        super(balanceServer);
        this.participantId = participantId;
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        coordinatorMetaInfo.updateOnlineParticipantIds(this.participantId, Command.NODE);
        balanceServer.work(new DecideTask(balanceServer,"NewAddParticipantTask"));
    }
}
