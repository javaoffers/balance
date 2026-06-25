package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

public class BalanceCoordinator implements Coordinator<AbstractBalanceServer> {

    @Override
    public void sharding(AbstractBalanceServer balanceServer) {

    }

    @Override
    public void broadcast(AbstractBalanceServer balanceServer) throws BroadcastException {

    }
}