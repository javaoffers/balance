package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ConsistencyCheckTask extends BalanceTask {

    public ConsistencyCheckTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        Role role = balanceServer.getRole();
        switch (role) {
            case COORDINATOR:
                //Read the latest coordinator messages from the cluster
                String coordinatorInfo = balanceServer.syncCoordinatorMetaInfo();
                if(coordinatorInfo != null){
                    CoordinatorMetaInfo synCm = GsonUtils.gson.fromJson(coordinatorInfo, CoordinatorMetaInfo.class);
                    CoordinatorMetaInfo cm = balanceServer.getCoordinatorMetaInfo();
                    if(!synCm.getCoordinatorId().equals(cm.getCoordinatorId())) {
                        //reset server.
                        balanceServer.start();
                    }else {
                        Set<String> pids = cm.getOnlineParticipantIds().keySet();
                        // Only when the first competition succeeds,
                        // or when the participant transitions from participant to coordinator,
                        // does it become empty
                        if(pids.isEmpty()) {
                            //Synchronize the participants
                            Set<String> participantIds = balanceServer.syncParticipantIds();
                            Map<String, Command> onlineParticipantIds = new HashMap<>();
                            for(String parId: participantIds) {
                                onlineParticipantIds.put(parId, Command.NODE);
                            }
                            cm.setOnlineParticipantIds(onlineParticipantIds);
                            //update coordinator meta info
                            balanceServer.updateCoordinator(cm.toString());
                            //start pending. when init participant do this
                            balanceServer.work(new PendingBroadcastTask(balanceServer));
                        }
                    }
                    return;
                }else{
                    //reset server.
                    balanceServer.start();
                }
                break;
            case PARTICIPANT:
                //检查一下coordinate在不在
                String participantMetaInfo = balanceServer.syncParticipantMetaInfo();
                String coordinatorMetaInfo = balanceServer.syncCoordinatorMetaInfo();
                if(participantMetaInfo == null || coordinatorMetaInfo == null){
                    balanceServer.start();
                }
                break;
            default:
                break;
        }
    }
}