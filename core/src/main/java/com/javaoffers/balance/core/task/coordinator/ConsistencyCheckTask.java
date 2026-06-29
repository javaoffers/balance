package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.ParticipantMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Consistency check is only triggered when the service starts or broadcast fails.
 */
public class ConsistencyCheckTask extends CoordinatorTask {

    public ConsistencyCheckTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        Role role = balanceServer.getRole();
        switch (role) {
            case COORDINATOR:
                //Read the latest coordinator messages from the cluster
                String coordinatorInfo = balanceServer.syncCoordinatorMetaInfo();
                if (coordinatorInfo != null) {
                    CoordinatorMetaInfo synCm = GsonUtils.gson.fromJson(coordinatorInfo, CoordinatorMetaInfo.class);
                    CoordinatorMetaInfo cm = balanceServer.getCoordinatorMetaInfo();
                    if (!synCm.getCoordinatorId().equals(cm.getCoordinatorId())) {
                        //reset server.
                        balanceServer.start();
                    } else {
                        //tip. Maybe NewAddParticipantTask ahead of ConsistencyCheckTask
                        //Synchronize the all participants
                        Set<String> participantIds = balanceServer.syncParticipantIds();
                        Map<String, Command> onlineParticipantIds = new HashMap<>();
                        for (String parId : participantIds) {
                            String participantMetaInfoStr = balanceServer.syncParticipantMetaInfoById(parId);
                            ParticipantMetaInfo participantMetaInfo = GsonUtils.gson.fromJson(participantMetaInfoStr, ParticipantMetaInfo.class);
                            if(participantMetaInfo.getSeq() != balanceServer.getSeq()){
                                onlineParticipantIds.put(parId, Command.NODE);
                            }else{
                                onlineParticipantIds.put(parId, participantMetaInfo.getCommand());
                            }
                        }
                        cm.setOnlineParticipantIds(onlineParticipantIds);
                        //start pending. when init participant do this
                        balanceServer.work(new DecideTask(balanceServer));
                    }
                    return;
                } else {
                    //reset server.
                    balanceServer.start();
                }
                break;
            case PARTICIPANT:
                //检查一下coordinate在不在
                String participantMetaInfo = balanceServer.syncParticipantMetaInfo();
                String coordinatorMetaInfo = balanceServer.syncCoordinatorMetaInfo();
                if (participantMetaInfo == null || coordinatorMetaInfo == null) {
                    balanceServer.start();
                }
                break;
            default:
                break;
        }
    }
}