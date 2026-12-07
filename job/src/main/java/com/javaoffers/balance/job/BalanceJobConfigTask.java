package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.BalanceTask;

public class BalanceJobConfigTask extends BalanceTask {
    private CronJobManager cronJobManager;
    public BalanceJobConfigTask(AbstractBalanceServer balanceServer, CronJobManager cronJobManager) {
        super(balanceServer);
        this.cronJobManager = cronJobManager;

    }
    @Override
    public void run() {
        BalanceServerConfiguration configuration = this.getBalanceServer().getBalanceServerConfiguration();
        JobBalanceMetaInfo balanceMetaInfo = (JobBalanceMetaInfo)configuration.getBalanceMetaInfo();
        balanceMetaInfo.setCronExpression(cronJobManager.getCronExpression());
    }
}
