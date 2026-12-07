package com.javaoffers.balance.job;

import com.javaoffers.balance.core.BalanceMetaInfo;

public class JobBalanceMetaInfo extends BalanceMetaInfo {
    private volatile String cronExpression;
    private String lastDoneDateTime;
    private boolean success;

    public String getLastDoneDateTime() {
        return lastDoneDateTime;
    }

    public void setLastDoneDateTime(String lastDoneDateTime) {
        this.lastDoneDateTime = lastDoneDateTime;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
