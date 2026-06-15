package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.role.Coordinator;

/**
 * create by cmj
 */
public class CoordinatorListenerImpl implements CoordinatorListener<CoordinatorMetaInfo> {

    @Override
    public void create(CoordinatorMetaInfo coordinatorMetaInfo, BalanceServer<?> balanceServer) {


    }

    @Override
    public void update(CoordinatorMetaInfo coordinatorMetaInfo, BalanceServer<?> balanceServer) {

    }

    @Override
    public void delete(CoordinatorMetaInfo coordinatorMetaInfo, BalanceServer<?> balanceServer) {
        try {
            Thread.sleep(5000);
        }catch (Exception e) {
            e.printStackTrace();
        }
        AbstractBalanceServer bs = (AbstractBalanceServer) balanceServer;
        bs.start();
    }
}