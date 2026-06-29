package com.javaoffers.balance.core;

import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;

import java.util.HashMap;
import java.util.Map;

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
    private long seq = 0;

    /**
     * this value from Coordinator server
     * key: partitionID.
     * value: participantID.
     */
    private Map<Integer, String> partitionsDesignation = new HashMap<>();

    /**
     * indicates the state of participate .
     */
    private Command command = Command.NODE;

    public String getHost() {
        return host;
    }

    public long getSeq() {
        return seq;
    }

    public Map<Integer, String> getPartitionsDesignation() {
        return partitionsDesignation;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setSeq(long seq) {
        this.seq = seq;
    }

    public void setPartitionsDesignation(Map<Integer, String> partitionsDesignation) {
        this.partitionsDesignation = partitionsDesignation;
    }

    @Override
    public String toString() {
        return GsonUtils.toJson(this);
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
}