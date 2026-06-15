package com.javaoffers.balance.spi.role;

import com.javaoffers.balance.spi.exception.BroadcastException;

/**
 * Coordinator. Used to control shard equalization.
 * create by cmj.
 * Feature:
 * Responsible for enforcing sharding capabilities. And broadcast the results of the shard.
 * Use two-stage advertising. Ensure the consistency of sharding of the cluster
 *
 */
public interface Coordinator<T> {

    /**
     * Sharding.
     */
    void sharding();

    /**
     * Broadcasting.
     */
    void broadcast() throws BroadcastException;

    /**
     * get data.
     */
    T getData();

    /**
     *获取参与者id.
     */
    String getCoordinatorId();

    /**
     * balanceId.
     */
    String getBalanceId();
}