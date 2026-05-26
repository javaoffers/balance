package com.javaoffers.balance.spi.role;

/**
 * Coordinator. Used to control shard equalization.
 * create by cmj.
 * Feature:
 * Responsible for enforcing sharding capabilities. And broadcast the results of the shard.
 * Use two-stage advertising. Ensure the consistency of sharding of the cluster
 *
 */
public interface Coordinator {

    /**
     * Sharding.
     */
    void sharding();

    /**
     * Broadcasting.
     */
    void broadcast();
}