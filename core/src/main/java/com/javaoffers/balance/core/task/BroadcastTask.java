package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

public class BroadcastTask extends BalanceTask {

    public BroadcastTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            BalanceServerConfiguration serverConfiguration = balanceServer.getBalanceServerConfiguration();
            Coordinator<String> coordinator = serverConfiguration.getCoordinator();
            coordinator.sharding();
            coordinator.broadcast();
        }catch (BroadcastException e) {
           e.printStackTrace();
           balanceServer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}