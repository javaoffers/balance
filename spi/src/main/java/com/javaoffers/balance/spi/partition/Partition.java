package com.javaoffers.balance.spi.partition;

/**
 * Partition. Abstract data on machines every day
 * create by cmj.
 */
public interface Partition {
    /**
     * Get the partition ID。
     *
     */
    int getPartitionId();

    /**
     * Obtain the owner.
     */
    String getOwner();

}