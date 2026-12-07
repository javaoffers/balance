package com.javaoffers.balance.job;

import com.javaoffers.balance.core.BalanceMetaInfo;

import java.util.concurrent.atomic.AtomicLong;

public class JobBalanceMetaInfo extends JobBalanceConfig {

    private String lastDoneDateTime;
    private boolean success;
    private AtomicLong successCount = new AtomicLong(0);
    private AtomicLong failCount = new AtomicLong(0);
    private AtomicLong recoupCount = new AtomicLong(0);

    public String getLastDoneDateTime() {
        return lastDoneDateTime;
    }

    public void setLastDoneDateTime(String lastDoneDateTime) {
        this.lastDoneDateTime = lastDoneDateTime;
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

}
