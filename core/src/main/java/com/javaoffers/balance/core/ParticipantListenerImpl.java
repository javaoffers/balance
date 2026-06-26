package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.ParticipantListener;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/26
 */
public class ParticipantListenerImpl implements ParticipantListener<ParticipantAckInfo> {

    @Override
    public void create(ParticipantAckInfo participantAckInfo, BalanceServer<?> balanceServer) {
        
    }

    @Override
    public void update(ParticipantAckInfo participantAckInfo, BalanceServer<?> balanceServer) {

    }

    @Override
    public void delete(ParticipantAckInfo participantAckInfo, BalanceServer<?> balanceServer) {

    }
}
