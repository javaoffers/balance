package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

/**
 * all participant done running Command -> FinishBroadcastTask
 */
public class FinishBroadcastTask extends CoordinatorTask {

    public FinishBroadcastTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
            coordinatorMetaInfo.setLastBroadcastCommand(Command.FINISH);

            //don't broadcast.
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}