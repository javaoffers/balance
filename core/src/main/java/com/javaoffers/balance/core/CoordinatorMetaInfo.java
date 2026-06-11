package com.javaoffers.balance.core;

import com.google.gson.Gson;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.partition.Partition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * CoordinatorMetaInfo.
 */
public class CoordinatorMetaInfo {
    /**
     * ip or host of Coordinator.
     */
    private String host;

    /**
     * Advertisement serial number.
     * If the current role is COORDINATOR. This data is effective
     */
    private AtomicLong broadcastSeq = new AtomicLong(0);

    /**
     * key: partitionID.
     * value: participantID.
     */
    private Map<Integer, String> partitionsDesignation = new HashMap<>();


    @Override
    public String toString() {
        return GsonUtils.toJson(this);
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }


}