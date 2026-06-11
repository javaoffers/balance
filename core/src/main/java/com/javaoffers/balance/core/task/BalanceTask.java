package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;

public abstract class BalanceTask implements Runnable {
    private AbstractBalanceServer balanceServer;
    public BalanceTask(AbstractBalanceServer balanceServer) {
        this.balanceServer = balanceServer;
    }

    public AbstractBalanceServer getBalanceServer() {
        return balanceServer;
    }
}