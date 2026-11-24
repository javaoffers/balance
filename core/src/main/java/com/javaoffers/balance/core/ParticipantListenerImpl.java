package com.javaoffers.balance.core;

import com.javaoffers.balance.core.task.coordinator.AccessParticipantAckTask;
import com.javaoffers.balance.core.task.coordinator.NewAddParticipantTask;
import com.javaoffers.balance.core.task.coordinator.ParticipantExitTask;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.listener.ParticipantListener;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/26
 */
public class ParticipantListenerImpl implements ParticipantListener<ParticipantAckInfo> {

    @Override
    public void create(ParticipantAckInfo participantAckInfo, BalanceServer<?> balanceServer) {
        AbstractBalanceServer abstractBalanceServer = (AbstractBalanceServer) balanceServer;
        abstractBalanceServer.work(new NewAddParticipantTask(abstractBalanceServer, participantAckInfo.getParticipantId()));
    }

    @Override
    public void update(ParticipantAckInfo participantAckInfo, BalanceServer<?> balanceServer) {
        AbstractBalanceServer abstractBalanceServer = (AbstractBalanceServer) balanceServer;
        abstractBalanceServer.work(new AccessParticipantAckTask(abstractBalanceServer, participantAckInfo));
    }

    @Override
    public void delete(ParticipantAckInfo participantAckInfo, BalanceServer<?> balanceServer) {
        AbstractBalanceServer abstractBalanceServer = (AbstractBalanceServer) balanceServer;
        abstractBalanceServer.work(new ParticipantExitTask(abstractBalanceServer, participantAckInfo.get(Command.EXITED)));
    }
}
