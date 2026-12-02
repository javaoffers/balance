package com.javaoffers.balance.spi.role;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.exception.BroadcastException;

/**
 * Coordinator. Used to control shard equalization.
 * create by cmj.
 * Feature:
 * Responsible for enforcing sharding capabilities. And broadcast the results of
 * the shard.
 * Use two-stage advertising. Ensure the consistency of sharding of the cluster
 *
 */
public interface Coordinator<S extends BalanceServer<?>> {

    /**
     * stop participant.
     */
    void pendingBroadcast(S balanceServer) throws BroadcastException;

    /**
     * Sharding.
     */
    void shardingBroadcast(S balanceServer) throws BroadcastException;

    /**
     * Inform participants that they can start running
     */
    void runningBroadcast(S balanceServer) throws BroadcastException;

    /**
     * Broadcast to the participants. Participants do not need an ack
     * @param balanceServer
     */
    void noAckBroadcast(S balanceServer, Broadcast broadcastInfo);

    /**
     * finish running work done. don't broadcast
     */
    void finishRunning(S balanceServer);

    /**
     * All shards failed.
     *
     * @param balanceServer
     */
    void failRunning(S balanceServer);

}
