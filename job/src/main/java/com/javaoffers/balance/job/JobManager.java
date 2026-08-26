package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.coordinator.RunningBroadcastTask;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;
import com.javaoffers.balance.spi.role.Role;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/7/19
 */
public class JobManager {
    private AbstractBalanceServer balanceServer;
    private ExecutorService executorService;
    private BalanceJob balanceJob;
    private JobAdaptor jobAdaptor;
    public JobManager(AbstractBalanceServer abstractBalanceServer,
                      BalanceJob balanceJob, ExecutorService executorService){
        this.balanceServer = abstractBalanceServer;
        this.balanceJob = balanceJob;
        this.executorService = executorService;
        this.jobAdaptor = new JobAdaptor(this.balanceServer, this.balanceJob);
    }

    public JobManager(AbstractBalanceServer abstractBalanceServer,
                      BalanceJob balanceJob){
         this(abstractBalanceServer, balanceJob, Executors.newFixedThreadPool(1));
    }

    public boolean balance(){

    }
    /**
     * 一般是给调度器使用的
     * @return
     */
    public boolean fire() {
        if(this.balanceServer.getRole() == Role.COORDINATOR){
            this.balanceServer.work(new RunningBroadcastTask(this.balanceServer));
            return true;
        }
        return false;
    }
}
