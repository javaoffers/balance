package com.javaoffers.balance.spi.role;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.exception.BroadcastException;

/**
 * Coordinator. Used to control shard equalization.
 * create by cmj.
 * Feature:
 * Responsible for enforcing sharding capabilities. And broadcast the results of the shard.
 * Use two-stage advertising. Ensure the consistency of sharding of the cluster
 *
 */
public interface Coordinator<S extends BalanceServer<?>> {

    /**
     * Sharding.
     */
     void sharding(S balanceServer);

    /**
     * Broadcasting.
     */
    void broadcast(S balanceServer) throws BroadcastException;

}