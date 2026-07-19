package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/7/19
 */
public class JobManager {
    private AbstractBalanceServer abstractBalanceServer;
    private ExecutorService executorService;
    private BalanceJob balanceJob;
    public JobManager(AbstractBalanceServer abstractBalanceServer){
        this.abstractBalanceServer = abstractBalanceServer;
        this.executorService = Executors.newCachedThreadPool();
        initJob();
    }

    private void initJob() {
        BalanceServerConfiguration configuration = this.abstractBalanceServer.getBalanceServerConfiguration();
        Coordinator coordinator = configuration.getCoordinator();
        Participant participant = configuration.getParticipant();

    }
}
