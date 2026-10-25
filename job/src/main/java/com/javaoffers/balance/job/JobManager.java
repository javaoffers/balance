package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.coordinator.RunningBroadcastTask;
import com.javaoffers.balance.spi.Command;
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
public abstract class JobManager extends AbstractScheduled {
    private AbstractBalanceServer balanceServer;
    private ExecutorService executorService;
    private BalanceJob balanceJob;
    private JobAdaptor jobAdaptor;
    //最小数量开启调度。
    private int limitFire = 1;
    public JobManager(AbstractBalanceServer abstractBalanceServer,
                      BalanceJob balanceJob,
                      ExecutorService executorService
                      ){
        this.balanceServer = abstractBalanceServer;
        this.balanceJob = balanceJob;
        this.executorService = executorService;
        this.jobAdaptor = new JobAdaptor(this.balanceServer, this.balanceJob, this);
        this.jobAdaptor.init();
    }

    public JobManager(AbstractBalanceServer abstractBalanceServer,
                      BalanceJob balanceJob){
         this(abstractBalanceServer, balanceJob, Executors.newFixedThreadPool(1));
    }

    public boolean balance(){

    }
    /**
     * 一般是给调度器使用的。表示可以启动服务一切消息准备就绪。准备
     * @return
     */
    public synchronized void fire() {
        this.balanceServer.start();
    }

    @Override
    public JobManager getJobManager() {
        return this;
    }

    protected boolean allow(){
        return this.balanceServer.getRole() == Role.COORDINATOR;
    }

    protected AbstractBalanceServer getBalanceServer() {
        return balanceServer;
    }

    protected ExecutorService getExecutorService() {
        return executorService;
    }

    protected BalanceJob getBalanceJob() {
        return balanceJob;
    }

    protected JobAdaptor getJobAdaptor() {
        return jobAdaptor;
    }

    protected int getLimitFire() {
        return limitFire;
    }
}
