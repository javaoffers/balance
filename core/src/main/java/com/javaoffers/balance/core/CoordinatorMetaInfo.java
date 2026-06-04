package com.javaoffers.balance.core;

import com.google.gson.Gson;
import com.javaoffers.balance.core.utils.GsonUtils;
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

    public Broadcast<List<Partition>> getBroadcast() {
        return broadcast;
    }

    public void setBroadcast(Broadcast<List<Partition>> broadcast) {
        this.broadcast = broadcast;
    }
}