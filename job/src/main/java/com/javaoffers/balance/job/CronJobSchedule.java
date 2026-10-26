package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一收口。做调度的入口
 */
public class CronJobSchedule {

    /**
     * jobs
     */
    final static Map<String, CronJobManager> cronJobManager = new HashMap<>();

    /**
     * 添加job
     * @param cjm
     */
    public void addCronJobManager(CronJobManager cjm) {
        cronJobManager.put(cjm.getBalanceJob().getClass().getName(), cjm);
    }

    /**
     * 开始调度.
     * @throws Exception
     */
    public void start() throws Exception {
        Scheduler scheduler = new StdSchedulerFactory().getScheduler();
        scheduler.clear();
        cronJobManager.forEach((jobKey, jobManager) -> {
            try {
                jobManager.fire();
                String jobName = jobManager.getBalanceJob().getClass().getName();
                // 调度
                AbstractBalanceServer balanceServer = jobManager.getBalanceServer();
                String balanceName = balanceServer.getBalanceServerConfiguration().getBalanceName();

                JobDetail job = JobBuilder.newJob(JOB.class)
                        .withIdentity(jobKey, jobName).build();

                Trigger trigger = TriggerBuilder.newTrigger()
                        .withIdentity("Trigger:" + balanceName, jobName)
                        .withSchedule(CronScheduleBuilder.cronSchedule(jobManager.getCronExpression())) // 每分钟
                        .build();

                scheduler.scheduleJob(job, trigger);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        scheduler.start();
    }

    public static class JOB implements Job {

        @Override
        public void execute(JobExecutionContext jobExecutionContext) {
            JobKey key = jobExecutionContext.getJobDetail().getKey();
            System.out.println(key.getName());
            cronJobManager.get(key.getName()).schedule();
        }
    }
}
