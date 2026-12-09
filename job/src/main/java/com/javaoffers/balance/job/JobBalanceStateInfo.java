package com.javaoffers.balance.job;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

public class JobBalanceStateInfo extends JobBalanceConfig {
    private String lastJobId;
    private String lastStartDateTime;
    private String lastDoneDateTime;
    private boolean success;
    private AtomicLong successCount = new AtomicLong(0);
    private AtomicLong failCount = new AtomicLong(0);
    private AtomicLong recoupCount = new AtomicLong(0);
    private String lastError ;
    private String lastErrorDateTime;

    public String getLastDoneDateTime() {
        return lastDoneDateTime;
    }

    public void setLastDoneDateTime(String lastDoneDateTime) {
        this.lastDoneDateTime = lastDoneDateTime;
    }

    public void setLastStartDateTime(String lastStartDateTime) {
        this.lastStartDateTime = lastStartDateTime;
    }

    public boolean isSuccess() {
        return success;
    }

    public void incRecoupCount(){
        recoupCount.incrementAndGet();
    }

    public void setSuccess(boolean success) {
        this.success = success;
        if (success) {
            this.successCount.incrementAndGet();
        }else {
            this.failCount.incrementAndGet();
        }
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
        this.lastErrorDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    public void setLastJobId(String jobId){
        this.lastJobId = jobId;
    }

}
