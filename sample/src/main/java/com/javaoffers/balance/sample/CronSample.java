package com.javaoffers.balance.sample;

import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

public class CronSample {
    public static void main(String[] args) throws SchedulerException {
        Scheduler scheduler = StdSchedulerFactory.getDefaultScheduler();

        JobDetail jobDetail = JobBuilder.newJob(HelloJob.class)
                .withIdentity("cronJob", "group1")
                .build();

        // 直接填写 Cron 表达式，例如每天中午 12 点执行
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity("cronTrigger", "group1")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0/1 * * * ?"))
                .build();

        scheduler.scheduleJob(jobDetail, trigger);
        scheduler.start();
    }

}
