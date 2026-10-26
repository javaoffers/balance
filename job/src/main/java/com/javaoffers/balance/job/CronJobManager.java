package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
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
        this.cronExpression = cronExpression;
    }

    public CronJobManager(AbstractBalanceServer abstractBalanceServer,
                          BalanceJob balanceJob, String cronExpression) {
        super(abstractBalanceServer, balanceJob);
        this.cronExpression = cronExpression;
    }

    public String getCronExpression() {
        return cronExpression;
    }
}
