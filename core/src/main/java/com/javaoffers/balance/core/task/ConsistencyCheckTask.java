package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.ParticipantMetaInfo;
import com.javaoffers.balance.core.task.coordinator.CoordinatorTask;
import com.javaoffers.balance.core.task.coordinator.DecideTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Consistency check is only triggered when the service starts or broadcast fails.
 * When an exception occurs during the operation of the entire cluster state machine,
 * a cluster consistency status check is performed
 */
public class ConsistencyCheckTask extends BalanceTask {
    private String from;
    public ConsistencyCheckTask(AbstractBalanceServer balanceServer,String from) {
        super(balanceServer);
        this.from = from;
    }

    @Override
    public void run() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        Role role = balanceServer.getRole();
        System.out.println(from+":当前的角色："+role.name() +
                ": " + balanceServer.getBalanceServerConfiguration().getCoordinatorId());
        switch (role) {
            case COORDINATOR:
                //Read the latest coordinator messages from the cluster
                String coordinatorInfo = balanceServer.syncCoordinatorId();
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
                            if(participantMetaInfoStr==null){
                                continue;
                            }
                            ParticipantMetaInfo participantMetaInfo = GsonUtils.gson.fromJson(participantMetaInfoStr, ParticipantMetaInfo.class);
                            if(participantMetaInfo == null){
                                continue;
                            }
                            if(participantMetaInfo.getSeq() != balanceServer.getSeq()){
                                onlineParticipantIds.put(parId, Command.NODE);
                            }else{
                                onlineParticipantIds.put(parId, participantMetaInfo.getCommand());
                            }
                        }
                        cm.setOnlineParticipantIds(onlineParticipantIds);
                        //start pending. when init participant do this
                        balanceServer.work(new DecideTask(balanceServer, "ConsistencyCheckTask"));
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
                String coordinatorMetaInfo = balanceServer.syncCoordinatorId();
                if (participantMetaInfo == null || coordinatorMetaInfo == null) {
                    balanceServer.start();
                }
                break;
            default:
                break;
        }
    }
}
