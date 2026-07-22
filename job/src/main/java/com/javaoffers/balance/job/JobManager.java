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
    private JobAdaptor jobAdaptor;
    public JobManager(AbstractBalanceServer abstractBalanceServer,
                      BalanceJob balanceJob, ExecutorService executorService){
        this.abstractBalanceServer = abstractBalanceServer;
        this.balanceJob = balanceJob;
        this.executorService = executorService;
        this.jobAdaptor = new JobAdaptor(this.abstractBalanceServer, this.balanceJob);

    }

    public JobManager(AbstractBalanceServer abstractBalanceServer,
                      BalanceJob balanceJob){
         this(abstractBalanceServer, balanceJob, Executors.newFixedThreadPool(1));
    }


}
