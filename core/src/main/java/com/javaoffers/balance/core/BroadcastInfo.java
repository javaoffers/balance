package com.javaoffers.balance.core;

import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.partition.Partition;

import java.util.List;
import java.util.Map;

/**
 * 广播的信息.
 */
public class BroadcastInfo implements Broadcast<Map<String,List<Integer>>>{
    /**
     * coordinatorId.
     */
    private String coordinatorId;
    /**
     * Broadcast segment information.
     * key: participantId, value: shardingId
     */
    private Map<String, List<Integer>> broadcastPartitions;

    /**
     * Broadcast commands
     */
    private Command command;

    /**
     * The serial number of this broadcast
     */
    private long seq;

    /**
     * 扩展的信息
     */
    private String extObj;

    public BroadcastInfo( String coordinatorId,
                          Map<String, List<Integer>> broadcastPartitions,
                         Command command,
                         long seq) {
        this.broadcastPartitions = broadcastPartitions;
        this.command = command;
        this.seq = seq;
        this.coordinatorId = coordinatorId;
    }

    @Override
    public long getSeq() {
        return this.seq;
    }

    @Override
    public Command getCommand() {
        return this.command;
    }

    /**
     * key: ParticipantId.
     * value: partitionIds
     */
    @Override
    public Map<String,List<Integer>> getData() {
        return this.broadcastPartitions;
    }

    @Override
    public String toString() {
        return GsonUtils.gson.toJson(this);
    }

    public String getExtObj() {
        return extObj;
    }

    public void setExtObj(String extObj) {
        this.extObj = extObj;
    }
}
