package com.javaoffers.balance.spi.role;

/**
 * Participants. Responsible for the execution of shards.
 * create by cmj.
 *
 */
public interface Participant<T> {

    /**
     * Receive the broadcast.
     */
    void accept();

    /**
     * Response.
     */
    void ack();

    /**
     * get data.
     */
    T getData();

    /**
     *获取参与者id.
     */
    String getParticipantId();

    /**
     * balanceId.
     */
    String getBalanceId();
}