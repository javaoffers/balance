package com.javaoffers.balance.core;

import com.javaoffers.balance.core.task.AckParticipantTask;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.role.Coordinator;

import java.util.concurrent.atomic.AtomicLong;

/**
 * create by cmj
 */
public class CoordinatorListenerImpl implements CoordinatorListener<BroadcastInfo> {

    @Override
    public void create(BroadcastInfo broadcastInfo, BalanceServer<?> balanceServer) {
        //ignore

    }

    @Override
    public void update(BroadcastInfo broadcastInfo, BalanceServer<?> balanceServer) {
        int broadcastSeq = broadcastInfo.getSeq();
        AbstractBalanceServer bs = (AbstractBalanceServer) balanceServer;
        BalanceServerConfiguration configuration = bs.getBalanceServerConfiguration();
        AtomicLong nowSeq = bs.getSeq();
        //Effective broadcasting
        bs.work(new AckParticipantTask(bs, broadcastInfo));
    }

    @Override
    public void delete(BroadcastInfo broadcastInfo, BalanceServer<?> balanceServer) {
        try {
            Thread.sleep(5000);
        }catch (Exception e) {
            e.printStackTrace();
        }
        AbstractBalanceServer bs = (AbstractBalanceServer) balanceServer;
        bs.start();
    }
}