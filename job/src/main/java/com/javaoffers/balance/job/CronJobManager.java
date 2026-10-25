package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.concurrent.ExecutorService;

public class CronJobManager extends JobManager  {
    static CronJobManager cronJobManager = null;
    private String cronExpression;
    public CronJobManager(AbstractBalanceServer abstractBalanceServer,
                          BalanceJob balanceJob, ExecutorService executorService, String cronExpression) {
        super(abstractBalanceServer, balanceJob, executorService);
        this.cronExpression = cronExpression;
    }

    public CronJobManager(AbstractBalanceServer abstractBalanceServer,
                          BalanceJob balanceJob, String cronExpression) {
        super(abstractBalanceServer, balanceJob);
        this.cronExpression = cronExpression;
    }

    public void start()  {
        try {
            fire();
            cronJobManager = this;
            // 调度
            AbstractBalanceServer balanceServer = this.getBalanceServer();
            String  coordinatorId = balanceServer.getBalanceServerConfiguration().getCoordinatorId();
            Scheduler scheduler = new StdSchedulerFactory().getScheduler();

            JobDetail job = JobBuilder.newJob(JOB.class)
                    .withIdentity("JobDetail:"+coordinatorId, "CronJobManager").build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("Trigger:"+coordinatorId, "CronJobManager")
                    .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression)) // 每分钟
                    .build();

            scheduler.scheduleJob(job, trigger);
            scheduler.start();

        }catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static class JOB implements Job{

        @Override
        public void execute(JobExecutionContext jobExecutionContext)  {
            System.out.println("任务执行时间: " + new java.util.Date());
            cronJobManager.schedule();
        }
    }

}
