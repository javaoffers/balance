package com.javaoffers.balance.spi;

import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.listener.ParticipantListener;

/**
 * @author cmj
 */
public interface BalanceServer<T> {
    /**
     * Create a namespace.
     * @param balanceId Used to identify unique namespaces.
     * @return
     */
    boolean createBalance(String balanceId, T data);

    /**
     * Create coordinators.
     * @param coordinatorId The entire service must be the same
     * @return
     */
    boolean createCoordinator(String coordinatorId, T data);

    /**
     * Create Participant.
     * @param participantId The entire service is different. You can also specify it as host
     * @return
     */
    boolean createParticipant(String participantId, T data);

    /**
     * Add listeners
     */
    void listenerParticipant(ParticipantListener<T> participantListener);

    /**
     * Monitoring coordinator
     */
    void listenerCoordinator(CoordinatorListener<T> coordinatorListener);

}