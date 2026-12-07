package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceMetaInfo;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class CronJobManager extends JobManager  {

    /**
     * Unify cron expression.
     */
    private String cronExpression;

    public CronJobManager(AbstractBalanceServer abstractBalanceServer,
                          BalanceJob balanceJob, ExecutorService executorService,
                          String cronExpression) {
        super(abstractBalanceServer, balanceJob, executorService);
        init(abstractBalanceServer, cronExpression);
    }

    public CronJobManager(AbstractBalanceServer abstractBalanceServer,
                          BalanceJob balanceJob, String cronExpression) {
        super(abstractBalanceServer, balanceJob);
        init(abstractBalanceServer, cronExpression);
    }

    private void init(AbstractBalanceServer abstractBalanceServer, String cronExpression) {
        this.cronExpression = cronExpression;
        BalanceServerConfiguration configuration = abstractBalanceServer.getBalanceServerConfiguration();
        JobBalanceMetaInfo jobBalanceMetaInfo = new JobBalanceMetaInfo();
        jobBalanceMetaInfo.setBalanceName(configuration.getBalanceName());
        jobBalanceMetaInfo.setCronExpression(this.cronExpression);
        configuration.setBalanceMetaInfo(jobBalanceMetaInfo);
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void resetExpression(String exp) {
        this.cronExpression = exp;
        this.getBalanceServer().work(new BalanceJobConfigTask(this.getBalanceServer(), this));
    }

    public void addJobConfigListener(CronJobSchedule cronJobSchedule){
        BalanceServerConfiguration configuration = this.getBalanceServer().getBalanceServerConfiguration();
        configuration.setServerListener(new JobServerListener(cronJobSchedule));
    }
}
