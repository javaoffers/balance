package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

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

    private final AtomicBoolean start = new AtomicBoolean(false);

    /**
     * 添加job
     * @param cjm
     */
    public void addCronJobManager(CronJobManager cjm) {
        cjm.addJobConfigListener(this);
        cronJobManager.put(cjm.getBalanceServer().getBalanceServerConfiguration().getBalanceName(), cjm);
    }

    public boolean isStart() {
        return start.get();
    }

    /**
     * 开始调度.
     * @throws Exception
     */
    public synchronized void start() throws Exception {
        if(!isStart()) {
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
            start.compareAndSet(false, true);
        }

    }

    /**
     * 重置调度器
     * @param balanceJob
     * @param exp
     * @throws Exception
     */
    public void reset(BalanceJob balanceJob, String jobName, String exp) throws Exception {
        String name = balanceJob.getClass().getName();
        CronJobManager cjm = cronJobManager.get(jobName);
        if (cjm == null) {
            throw new IllegalArgumentException("CronJobManager not found for: " + name);
        }
        String balanceName = cjm.getBalanceServer()
                .getBalanceServerConfiguration().getBalanceName();
        JobKey jobKey = JobKey.jobKey(name, name);

        TriggerKey oldKey = TriggerKey.triggerKey("Trigger:" + balanceName, name);
        CronTrigger newTrigger = TriggerBuilder.newTrigger()
                .withIdentity("Trigger:" + balanceName, name)
                .forJob(jobKey)
                .withSchedule(CronScheduleBuilder.cronSchedule(exp))
                .build();
        scheduler.rescheduleJob(oldKey, newTrigger);
        cjm.resetExpression(exp);
    }

    public Map<String, CronJobManager> getCronJobManager(){
        return cronJobManager;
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
