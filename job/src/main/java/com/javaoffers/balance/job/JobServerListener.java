package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.AbstractServerListener;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.utils.GsonUtils;

public class JobServerListener extends AbstractServerListener<JobBalanceConfig> {

    private CronJobSchedule cronJobSchedule;

    public JobServerListener(CronJobSchedule cronJobSchedule) {
        this.cronJobSchedule = cronJobSchedule;
    }

    @Override
    public void notify(JobBalanceConfig t) {
        System.out.println("job notify : " + GsonUtils.toJson(t));
        String jobName = t.getBalanceName();
        CronJobManager cronJobManager = cronJobSchedule.getCronJobManager().get(jobName);
        if (cronJobManager == null) {
            return;
        }
        AbstractBalanceServer balanceServer = cronJobManager.getBalanceServer();
        BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
        //配置没有变化进行重置调度
        if (cronJobManager.getCronExpression().equals(t.getCronExpression())
                && configuration.getShardingNum() == t.getShardingNum()
                && configuration.getParticipantFailLimit() == t.getParticipantFailLimit()
                && configuration.getRecoup() == t.getRecoup()) {
            return;
        }
        try {
            balanceServer.work(new BalanceJobConfigTask(balanceServer, cronJobSchedule, t));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Class metaClass() {
        return JobBalanceConfig.class;
    }

}
