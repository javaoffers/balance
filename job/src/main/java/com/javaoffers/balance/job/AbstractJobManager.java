package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/7/19
 */
public class AbstractJobManager {
    private AbstractBalanceServer abstractBalanceServer;
    private ExecutorService executorService;
    private BalanceJob balanceJob;

    public AbstractJobManager(AbstractBalanceServer abstractBalanceServer, ExecutorService executorService,BalanceJob balanceJob){
        this.abstractBalanceServer = abstractBalanceServer;
        this.executorService = executorService;
        this.balanceJob = balanceJob;
        initJob();
    }

    private void initJob() {
        try {
            BalanceServerConfiguration configuration = this.abstractBalanceServer.getBalanceServerConfiguration();
            JobAdaptor jobAdaptor = new JobAdaptor(this.abstractBalanceServer, this.balanceJob);
            Class<? extends BalanceServerConfiguration> configurationClass = configuration.getClass();
            Field coordinator = configurationClass.getDeclaredField("coordinator");
            coordinator.setAccessible(true);
            coordinator.set(configuration, jobAdaptor);

            Field participants = configurationClass.getDeclaredField("participants");
            participants.setAccessible(true);
            participants.set(configuration, jobAdaptor);

            this.abstractBalanceServer.start();
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
