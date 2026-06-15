package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.utils.GsonUtils;

/**
 * Coordinator Created Task
 */
public class CoordinatorCreatedTask extends BalanceTask {

    public CoordinatorCreatedTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        //Whether it was created by oneself, when the participant transitioned to the coordinator
        AbstractBalanceServer balanceServer = getBalanceServer();
        String coordinatorMetaInfoStr = balanceServer.syncCoordinatorMetaInfo();
        CoordinatorMetaInfo coordinatorMetaInfo = GsonUtils.gson.fromJson(coordinatorMetaInfoStr, CoordinatorMetaInfo.class);
        boolean isSame = balanceServer.getBalanceServerConfiguration().getCoordinatorId()
                .equalsIgnoreCase(coordinatorMetaInfo.getCoordinatorId());

        if (isSame) {
            return;
        }
        //ignore
    }
}