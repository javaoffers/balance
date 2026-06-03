package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.partition.Partition;

import java.util.List;

/**
 * CoordinatorMetaInfo.
 */
public class CoordinatorMetaInfo {
    /**
     * ip or host of Coordinator.
     */
    private String host;

    /**
     * broadcast info.
     */
    private Broadcast<List<Partition>> broadcast;


}