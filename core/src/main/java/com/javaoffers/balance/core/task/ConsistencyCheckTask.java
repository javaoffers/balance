package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.spi.role.Role;

public class ConsistencyCheckTask extends BalanceTask {

    public ConsistencyCheckTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        Role role = balanceServer.getRole();
    }
}