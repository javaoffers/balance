package com.javaoffers.balance.spi.strategy;

import com.javaoffers.balance.spi.partition.Partition;

/**
 * Balance. For users
 */
public interface Balance {

    /**
     * Partition information.
     * @return
     */
    Partition partition();
}