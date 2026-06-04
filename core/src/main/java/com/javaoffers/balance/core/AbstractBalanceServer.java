package com.javaoffers.balance.core;

import com.javaoffers.balance.core.utils.NetUtils;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.role.Role;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * AbstractBalanceServer.
 */
public abstract class AbstractBalanceServer implements BalanceServer<String> {

    /**
     * Configuration information.
     */
    private BalanceServerConfiguration balanceServerConfiguration;

    /**
     * Advertisement serial number.
     * If the current role is COORDINATOR. This data is effective
     */
    private AtomicInteger broadcastSeq = new AtomicInteger(0);

    /**
     * Current service roles
     */
    private volatile Role role = Role.NODE;


    /**
     * start balance server
     */
    public void start() {

        if(this.balanceServerConfiguration == null){
            throw new IllegalStateException("balanceServerConfiguration is null");
        }

        //Initialize the balanceID namespace
        createBalance(this.balanceServerConfiguration.getBalanceId(), balanceServerConfiguration.getBalanceName());

        //Start trying to join the cluster as coordinator
        boolean coordinator = tryAsCoordinator();

        //Start trying to join the cluster as participant

    }

    /**
     * Start trying to join the cluster as coordinator
     */
    private boolean tryAsCoordinator() {

        CoordinatorMetaInfo coordinatorMetaInfo = new CoordinatorMetaInfo();
        coordinatorMetaInfo.setHost(NetUtils.getIp());

        //Competition coordinator node
        boolean ok = createCoordinator(balanceServerConfiguration.getCoordinatorId(), coordinatorMetaInfo.toString());

        //If the coordinator succeeds then to le


        return true;
    }




    private CoordinatorMetaInfo buildCoordinatorMetaInfo(String coordinatorId){

    }

    /**
     * Obtain the largest serial number from the global system.
     * @return seq
     */
    abstract int getMaxBroadcastSeq();

}