package com.javaoffers.balance.spi;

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
     * @param coordinatorId
     * @return
     */
    boolean createCoordinator(String coordinatorId, T data);


    /**
     * Create Participant.
     * @param participantId
     * @return
     */
    boolean createParticipant(String participantId, T data);

    /**
     * 添加监听者
     */
    void addListener();

}