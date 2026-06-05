package com.javaoffers.balance.core;

import com.javaoffers.balance.core.utils.NetUtils;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.ParticipantListener;
import com.javaoffers.balance.spi.role.Role;

import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * AbstractBalanceServer.
 */
public abstract class AbstractBalanceServer implements BalanceServer<String> {
    public static String BALANCE_SERVER = "/balance-server/";
    /**
     * Configuration information.
     */
    private BalanceServerConfiguration balanceServerConfiguration;

    /**
     * Current service roles
     */
    private volatile Role role = Role.NODE;


    /**
     * start balance server
     */
    public void start() {

        if (this.balanceServerConfiguration == null) {
            throw new IllegalStateException("balanceServerConfiguration is null");
        }

        //Initialize the balanceID namespace
        createBalance(this.balanceServerConfiguration.getBalanceId(), balanceServerConfiguration.getBalanceName());

        //Start trying to join the cluster as coordinator
        boolean coordinator = tryAsCoordinator();

        //Start trying to join the cluster as participant

    }

    @Override
    public boolean createBalance(String balanceId, String data) {
        String balanceServer = buildBalanceNameSpace(balanceId);
        createBalanceNameSpace(balanceServer, data);
        createParticipantNameSpace(getParticipantNameSpace(balanceServer, this.balanceServerConfiguration.getParticipantId()));
        return true;
    }

    private String buildBalanceNameSpace(String balanceId) {
        return  BALANCE_SERVER + balanceId;
    }

    private String getParticipantNameSpace(String balanceServer, String participantId) {
        return balanceServer + "/" + participantId;
    }

    /**
     * Start trying to join the cluster as coordinator
     */
    private boolean tryAsCoordinator() {

        CoordinatorMetaInfo coordinatorMetaInfo = new CoordinatorMetaInfo();
        coordinatorMetaInfo.setHost(NetUtils.getIp());

        //Competition coordinator node
        boolean ok = createCoordinator(balanceServerConfiguration.getCoordinatorId(), coordinatorMetaInfo.toString());

        //If the coordinator succeeds then to Listens
        if (ok) {
            //listenParticipant
            listenerParticipant(balanceServerConfiguration.getParticipantListener());


        }

        return true;
    }

    public void listenerParticipant(ParticipantListener<String> participantListener) {

    }


    private CoordinatorMetaInfo buildCoordinatorMetaInfo(String coordinatorId) {

    }

    /**
     * Obtain the largest serial number from the global system.
     *
     * @return seq
     */
    abstract int getMaxBroadcastSeq();

    abstract void createBalanceNameSpace(String balanceId, String data);

    abstract void createParticipantNameSpace(String participantId);
}