package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.ParticipantAckInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;

import java.util.Map;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/29
 */
public class AccessParticipantAckTask extends CoordinatorTask {
    private ParticipantAckInfo participantAckInfo;
    public AccessParticipantAckTask(AbstractBalanceServer balanceServer, ParticipantAckInfo participantAckInfo) {
        super(balanceServer);
        this.participantAckInfo = participantAckInfo;
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        Map<String, Command> onlineParticipantIds = balanceServer.getCoordinatorMetaInfo().getOnlineParticipantIds();
        //expire seq ,so ignore it
        if(this.participantAckInfo.getSeq() != balanceServer.getSeq()){
            return;
        }
        onlineParticipantIds.put(this.participantAckInfo.getParticipantId(), this.participantAckInfo.getCommand());
    }
}
