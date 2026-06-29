package com.javaoffers.balance.core;

import com.javaoffers.balance.core.task.RestartTask;
import com.javaoffers.balance.core.task.pariticipant.ParticipantAckTask;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.CoordinatorListener;

import java.util.concurrent.atomic.AtomicLong;

/**
 * create by cmj
 * CoordinatorListener for participant.
 */
public class CoordinatorListenerImpl implements CoordinatorListener<BroadcastInfo> {

    @Override
    public void create(BroadcastInfo broadcastInfo, BalanceServer<?> balanceServer) {
        //ignore
    }

    @Override
    public void update(BroadcastInfo broadcastInfo, BalanceServer<?> balanceServer) {
        AbstractBalanceServer bs = (AbstractBalanceServer) balanceServer;
        //Effective broadcasting
        bs.work(new ParticipantAckTask(bs, broadcastInfo));
    }

    @Override
    public void delete(BroadcastInfo broadcastInfo, BalanceServer<?> balanceServer) {
        try {
            Thread.sleep(5000);
        }catch (Exception e) {
            e.printStackTrace();
        }
        AbstractBalanceServer bs = (AbstractBalanceServer) balanceServer;
        bs.work(new RestartTask(bs));
    }
}