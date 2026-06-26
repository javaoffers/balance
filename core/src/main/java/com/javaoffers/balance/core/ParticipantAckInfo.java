package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.Command;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/26
 */
public class ParticipantAckInfo {
    private String participantId;
    private long seq;
    private Command command;

    public String getParticipantId() {
        return participantId;
    }

    public long getSeq() {
        return seq;
    }

    public Command getCommand() {
        return command;
    }
}
