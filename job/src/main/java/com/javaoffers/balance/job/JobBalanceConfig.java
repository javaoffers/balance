package com.javaoffers.balance.job;

import com.javaoffers.balance.core.BalanceMetaInfo;

/**
 * 用于支持动态配置.
 */
public class JobBalanceConfig extends BalanceMetaInfo {

    private volatile String cronExpression;

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }
}
