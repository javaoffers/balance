package com.javaoffers.balance.core;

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
     * Broadcast segment information.
     * key: participantId, value: shardingId
     */
    private Map<String,List<Integer>> broadcastPartitions;

    /**
     * Broadcast commands
     */
    private Command command;

    /**
     * The serial number of this broadcast
     */
    private int seq;

    public BroadcastInfo(Map<String, List<Integer>> broadcastPartitions, Command command, int seq) {
        this.broadcastPartitions = broadcastPartitions;
        this.command = command;
        this.seq = seq;
    }

    @Override
    public int getSeq() {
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
}