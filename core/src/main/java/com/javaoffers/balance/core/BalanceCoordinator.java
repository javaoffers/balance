package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.role.Coordinator;

public class BalanceCoordinator implements Coordinator {

    /**
     * The coordinator's metadata.
     */
    private CoordinatorMetaInfo coordinatorMetaInfo;

    /**
     * Data from the last broadcast
     */
    private BroadcastInfo lastBroadcastInfo;

    @Override
    public void sharding() {

    }

    @Override
    public void broadcast() {

    }

    @Override
    public Object getData() {
        return null;
    }

    @Override
    public String getCoordinatorId() {
        return "";
    }

    @Override
    public String getBalanceId() {
        return "";
    }
}