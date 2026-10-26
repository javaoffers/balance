package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.coordinator.RunningBroadcastTask;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public abstract class AbstractScheduled {

    public void schedule() {
        System.out.println("schedule role : "+getJobManager().allow());
         if(getJobManager().allow()) {
             AbstractBalanceServer balanceServer = getBalanceServer();
             balanceServer.work(new RunningBroadcastTask(balanceServer));
         }
    }

    /**
     * 检查是否允许调度
     * @return
     */
    abstract boolean allow() ;

    /**
     * 获取AbstractBalanceServer
     * @return
     */
    abstract AbstractBalanceServer getBalanceServer();

    public abstract AbstractScheduled getJobManager();


}
