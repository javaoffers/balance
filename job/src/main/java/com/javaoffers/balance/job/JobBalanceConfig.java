package com.javaoffers.balance.job;

import com.javaoffers.balance.core.BalanceMetaInfo;

/**
 * 用于支持动态配置.
 * 如果新增配置，需要同步修改 {@link JobServerListener}
 */
public class JobBalanceConfig extends BalanceMetaInfo {

    private volatile String cronExpression;

    private volatile int shardingNum;

    private volatile int participantFailLimit ;

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public int getShardingNum() {
        return shardingNum;
    }

    public void setShardingNum(int shardingNum) {
        this.shardingNum = shardingNum;
    }

    public int getParticipantFailLimit() {
        return participantFailLimit;
    }

    public void setParticipantFailLimit(int participantFailLimit) {
        this.participantFailLimit = participantFailLimit;
    }
}
