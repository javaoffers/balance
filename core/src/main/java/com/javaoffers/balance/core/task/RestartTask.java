package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;

public class RestartTask extends BalanceTask {

    public RestartTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        getBalanceServer().start();
    }
}