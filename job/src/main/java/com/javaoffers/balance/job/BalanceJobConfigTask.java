package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.BalanceTask;

import com.javaoffers.balance.core.task.coordinator.DecideTask;
import java.util.Map;

public class BalanceJobConfigTask extends BalanceTask {
    private CronJobSchedule cronJobSchedule;
    private CronJobManager cronJobManager;
    private String jobName;
    private JobBalanceConfig jobBalanceConfig;
    public BalanceJobConfigTask(AbstractBalanceServer balanceServer,
                                CronJobSchedule cronJobSchedule, JobBalanceConfig jobBalanceConfig) {
        super(balanceServer);
        this.cronJobSchedule = cronJobSchedule;
        this.jobName = jobBalanceConfig.getBalanceName();
        this.cronJobManager = cronJobSchedule.getCronJobManager().get(jobName);
        this.jobBalanceConfig = jobBalanceConfig;
    }
    @Override
    public void run() {
        try {
            AbstractBalanceServer balanceServer = this.getBalanceServer();
            BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
            boolean needDecide = false;
            if(jobBalanceConfig.getShardingNum() != configuration.getShardingNum()){
                configuration.setShardingNum(jobBalanceConfig.getShardingNum());
                needDecide = true;
            }
            if(jobBalanceConfig.getParticipantFailLimit() != configuration.getParticipantFailLimit()){
                configuration.setParticipantFailLimit(jobBalanceConfig.getParticipantFailLimit());
            }

            if(jobBalanceConfig.getRecoup() != configuration.getRecoup()){
                configuration.setRecoup(jobBalanceConfig.getRecoup());
            }

            if(needDecide){
                balanceServer.work(new DecideTask(balanceServer, "BalanceJobConfigTask"));
            }

            BalanceJob balanceJob = cronJobManager.getBalanceJob();
            //保证调度任务开始之后才能
            if (!cronJobSchedule.isStart()){
                getBalanceServer().work( this,1);
                return;
            }
            cronJobSchedule.reset(balanceJob, jobName, this.jobBalanceConfig.getCronExpression());
            JobBalanceConfig balanceMetaInfo = (JobBalanceConfig)configuration.getBalanceMetaInfo();
            balanceMetaInfo.setCronExpression(jobBalanceConfig.getCronExpression());
            cronJobManager.resetExpression(jobBalanceConfig.getCronExpression());
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}
