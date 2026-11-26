package com.javaoffers.balance.core;

import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;

import java.util.*;

public class ParticipantMetaInfo {

    /**
     * server id.
     */
    private String participantId;

    /**
     * ip or host of Participant.
     */
    private String host;

    /**
     * this value from Coordinator server
     */
    private volatile long seq = 0;

    /**
     * this value from Coordinator server
     * key: partitionID.
     * value: participantID.
     */
    private volatile List<Integer> shardingNums  = new ArrayList<>();

    /**
     * lastFailShardingIds  .
     */
    private volatile List<Integer> failShardingNums = new ArrayList<>();

    /**
     * indicates the state of participate .
     */
    private volatile Command command = Command.NODE;

    /**
     * Additional Information.
     * one time use. The string will be cleared after the toString function is executed.
     */
    private Map<String,String> extra = new HashMap<>();

    public String getHost() {
        return host;
    }

    public long getSeq() {
        return seq;
    }

    public List<Integer> getShardingNums() {
        return shardingNums;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setSeq(long seq) {
        this.seq = seq;
    }

    public void setPartitionsDesignation(List<Integer> shardingNums) {
        this.shardingNums = shardingNums;
    }

    @Override
    public String toString() {
        String json = GsonUtils.toJson(this);
        this.extra = null;
        return json;
    }

    public String getParticipantId() {
        return participantId;
    }

    public void setParticipantId(String participantId) {
        this.participantId = participantId;
    }

    public void setCommand(Command command) {
        this.command = command;
    }

    public Command getCommand() {
        return command;
    }

    public void setFailShardingNums(List<Integer> lastFailShardingIds) {
        this.failShardingNums = lastFailShardingIds;
    }

    public void setExtra(Map<String,String> extra) {
        this.extra = extra;
    }
}