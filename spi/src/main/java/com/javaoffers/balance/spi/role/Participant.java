package com.javaoffers.balance.spi.role;

import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;

/**
 * Participants. Responsible for the execution of shards.
 * create by cmj.
 *
 */
public interface Participant<T extends Broadcast> {

    /**
     * Receive the broadcast.
     * @return indicates state of response command.
     */
    Command accept(T broadcast);

    /**
     * post Accept
     * @param command from accept
     */
    default void postAccept(Command accept, T broadcast){};

}
