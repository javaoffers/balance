package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.listener.ParticipantListener;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;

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
     * coordinatorId. USUALLY as host or ip
     */
    private String coordinatorId;

    /**
     * participantId. USUALLY as host or ip
     */
    private String participantId;

    /**
     * coordinatorListener
     */
    private CoordinatorListener<String> coordinatorListener;

    /**
     * participantListener
     */
    private ParticipantListener<String> participantListener;

    /**
     * coordinator.
     */
    private Coordinator<String> coordinator;

    /**
     * participant
     */
    private Participant<String> participant;

    //BalanceServerConfiguration
    public BalanceServerConfiguration(String balanceId, String balanceName,
                                      String coordinatorId, String participantId,
                                      CoordinatorListener<String> coordinatorListener,
                                      ParticipantListener<String> participantListener,
                                      Coordinator<String> coordinator, Participant<String> participant) {
        this.balanceId = balanceId;
        this.balanceName = balanceName;
        this.coordinatorId = coordinatorId;
        this.participantId = participantId;
        this.coordinatorListener = coordinatorListener;
        this.participantListener = participantListener;
        this.coordinator = coordinator;
        this.participant = participant;
    }

    public String getBalanceId() {
        return balanceId;
    }

    public String getBalanceName() {
        return balanceName;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public String getParticipantId() {
        return participantId;
    }

    public CoordinatorListener<String> getCoordinatorListener() {
        return coordinatorListener;
    }

    public ParticipantListener<String> getParticipantListener() {
        return participantListener;
    }

    public Coordinator<String> getCoordinator() {
        return coordinator;
    }

    public Participant<String> getParticipant() {
        return participant;
    }
}