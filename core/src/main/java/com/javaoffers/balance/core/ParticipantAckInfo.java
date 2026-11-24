package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.Command;

import java.util.Collections;
import java.util.List;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/26
 */
public class ParticipantAckInfo {
    private String participantId;
    private long seq;
    private Command command;
    private List<Integer> failShardingNums;

    public String getParticipantId() {
        return participantId;
    }

    public long getSeq() {
        return seq;
    }

    public Command getCommand() {
        return command;
    }

    public List<Integer> getFailShardingNums() {
        return failShardingNums == null? Collections.EMPTY_LIST : failShardingNums;
    }

    public ParticipantAckInfo get(Command command){
        ParticipantAckInfo participantAckInfo = new ParticipantAckInfo();
        participantAckInfo.participantId = this.participantId;
        participantAckInfo.seq = this.seq;
        participantAckInfo.command = command;
        return participantAckInfo;
    }
}
