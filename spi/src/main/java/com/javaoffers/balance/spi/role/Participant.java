package com.javaoffers.balance.spi.role;

/**
 * Participants. Responsible for the execution of shards.
 * create by cmj.
 *
 */
public interface Participant {

    /**
     * Receive the broadcast.
     */
    void accept();

    /**
     * Response.
     */
    void ack();
}