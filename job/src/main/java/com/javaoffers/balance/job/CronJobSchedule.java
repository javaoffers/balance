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

    Scheduler scheduler =new StdSchedulerFactory().getScheduler();

    public CronJobSchedule() throws SchedulerException {}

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

    /**
     * 重置调度器
     * @param balanceJob
     * @param exp
     * @throws Exception
     */
    public void reset(BalanceJob balanceJob, String exp) throws Exception {
        String name = balanceJob.getClass().getName();
        JobKey jobKey = JobKey.jobKey(name, name);

        // 1. 暂停任务
        scheduler.pauseJob(jobKey);

        // 2. 构建新的 Trigger（例如修改 Cron 表达式）
        CronTrigger newTrigger = TriggerBuilder.newTrigger()
                .withIdentity(name, name)
                .withSchedule(CronScheduleBuilder.cronSchedule(exp))
                .build();

        // 3. 执行替换
        scheduler.rescheduleJob(TriggerKey.triggerKey(name, name), newTrigger);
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
