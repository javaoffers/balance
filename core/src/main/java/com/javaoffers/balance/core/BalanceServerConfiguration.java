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
    private CoordinatorListener<CoordinatorMetaInfo> coordinatorListener;

    /**
     * participantListener
     */
    private ParticipantListener<ParticipantMetaInfo> participantListener;

    /**
     * coordinator.
     */
    private Coordinator coordinator;

    /**
     * participant
     */
    private Participant participant;

    /**
     * shardingNum.
     * if sharding num is -1. it means auto sharding num . eq participant nums
     */
    private int shardingNum;

    //BalanceServerConfiguration
    public BalanceServerConfiguration(int shardingNum, String balanceId, String balanceName,
                                      String coordinatorId, String participantId,
                                      CoordinatorListener<CoordinatorMetaInfo> coordinatorListener,
                                      ParticipantListener<ParticipantMetaInfo> participantListener,
                                      BalanceCoordinator coordinator, BalanceParticipant participant) {
        this.shardingNum = shardingNum;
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

    public CoordinatorListener<CoordinatorMetaInfo> getCoordinatorListener() {
        return coordinatorListener;
    }

    public ParticipantListener<ParticipantMetaInfo> getParticipantListener() {
        return participantListener;
    }

    public Coordinator getCoordinator() {
        return coordinator;
    }

    public Participant getParticipant() {
        return participant;
    }

    public int getShardingNum() {
        return shardingNum;
    }

    public void setCoordinator(Coordinator coordinator) {
        this.coordinator = coordinator;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }
}