package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.listener.ParticipantListener;

/**
 * BalanceServerConfiguration
 */
public class BalanceServerConfiguration {
    /**
     * balanceId. The only one in the entire situation
     */
    private String balanceId;

    /**
     * balanceName.
     */
    private String balanceName;

    /**
     * coordinatorId.
     */
    private String coordinatorId;

    /**
     * participantId.
     */
    private String participantId;

    /**
     * coordinatorListener
     */
    private CoordinatorListener<?> coordinatorListener;

    /**
     * participantListener
     */
    private ParticipantListener<?> participantListener;


    public BalanceServerConfiguration() {
    }

    public String getBalanceId() {
        return balanceId;
    }

    public void setBalanceId(String balanceId) {
        this.balanceId = balanceId;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public void setCoordinatorId(String coordinatorId) {
        this.coordinatorId = coordinatorId;
    }

    public String getParticipantId() {
        return participantId;
    }

    public void setParticipantId(String participantId) {
        this.participantId = participantId;
    }

    public CoordinatorListener<?> getCoordinatorListener() {
        return coordinatorListener;
    }

    public void setCoordinatorListener(CoordinatorListener<?> coordinatorListener) {
        this.coordinatorListener = coordinatorListener;
    }

    public ParticipantListener<?> getParticipantListener() {
        return participantListener;
    }

    public void setParticipantListener(ParticipantListener<?> participantListener) {
        this.participantListener = participantListener;
    }

    public String getBalanceName() {
        return balanceName;
    }

    public void setBalanceName(String balanceName) {
        this.balanceName = balanceName;
    }
}