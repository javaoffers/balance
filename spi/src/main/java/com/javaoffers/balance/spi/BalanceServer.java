package com.javaoffers.balance.spi;

import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.listener.ParticipantListener;

import java.util.Set;

/**
 * @author cmj
 */
public interface BalanceServer<T> {
    /**
     * Create a namespace.
     * @param balanceId Used to identify unique namespaces.
     * @return
     */
    boolean createBalance(String nameSpace, String balanceId, T data);

    /**
     * Create coordinators.
     * @param coordinatorNameSpace The entire service must be the same
     * @return
     */
    boolean createCoordinator(String coordinatorNameSpace, T data);

    /**
     * delete coordinatorId
     * @param coordinatorId coordinatorId
     * @return b
     */
    boolean deleteCoordinator(String coordinatorId);

    /**
     *  update Coordinator
     * @param coordinatorNameSpace coordinatorId
     * @param data data
     * @return
     */
    boolean updateCoordinator(String coordinatorNameSpace, T data);

    /**
     * read coordinator meta info. Every reading is the latest data.
     * @return
     */
    T syncCoordinatorId();

    /**
     * Create Participant.
     * @param participantId The entire service is different. You can also specify it as host
     * @return
     */
    boolean createParticipant(String participantId, T data);

    /**
     * deleteParticipant
     * @param participantId
     * @return
     */
    boolean deleteParticipant(String participantId);

    /**
     * 创建临时的失败节点快照.
     * @param faildownId
     * @param data
     * @return
     */
    boolean createFailDown(String faildownId, T data);

    /**
     * update participant data
     * @param participantId participantId
     * @param data data
     * @return bool
     */
    boolean updateParticipant(String participantId, T data);

    /**
     * read Participant meta info. Every reading is the latest data.
     * for participant of Role
     * @return
     */
    T syncParticipantMetaInfo();

    /**
     * syncParticipantMetaInfoById for coordinator of Role
     * @param participantId
     * @return
     */
    T syncParticipantMetaInfoById(String participantId);

    /**
     * Read all the ids of the participants.
     */
    Set<String> syncParticipantIds();

    /**
     * Add listeners. Maintain idempotency.
     */
    void listenerParticipant(ParticipantListener<?> participantListener);

    /**
     * Monitoring coordinator. Maintain idempotency.
     */
    void listenerCoordinator(CoordinatorListener<?> coordinatorListener);

    /**
     * 监听 server.
     * 全局只执行一次.
     */
    void listenerServer();

    /**
     * when reset server
     */
    void cleanAllListener();

}
