package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractServerListener;
import com.javaoffers.balance.core.utils.GsonUtils;

public class JobServerListener extends AbstractServerListener<JobBalanceConfig>{

    private CronJobSchedule cronJobSchedule;

    public JobServerListener(CronJobSchedule cronJobSchedule) {
        this.cronJobSchedule = cronJobSchedule;
    }

    @Override
    public void notify(JobBalanceConfig t) {
        System.out.println("job notify : "+ GsonUtils.toJson(t));
        String jobName = t.getBalanceName();
        CronJobManager cronJobManager = cronJobSchedule.getCronJobManager().get(jobName);
        if(cronJobManager == null){
            return;
        }
        if(cronJobManager.getCronExpression().equals(t.getCronExpression())){
            return;
        }
        try{
            cronJobManager.getBalanceServer().work(new BalanceJobConfigTask(cronJobManager.getBalanceServer(), cronJobSchedule,t));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public Class metaClass() {
        return JobBalanceConfig.class;
    }

}
