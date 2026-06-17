package com.javaoffers.balance.spi.role;

import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;

/**
 * Participants. Responsible for the execution of shards.
 * create by cmj.
 *
 */
public interface Participant {

    /**
     * Receive the broadcast.
     * @return indicates state of response command.
     */
    Command accept(Broadcast<?> broadcast);

    /**
     *获取参与者id.
     */
    String getParticipantId();

    /**
     * balanceId.
     */
    String getBalanceId();
}