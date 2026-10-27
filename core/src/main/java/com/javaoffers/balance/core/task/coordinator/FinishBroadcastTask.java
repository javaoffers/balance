package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;

/**
 * all participant done running Command -> FinishBroadcastTask
 */
public class FinishBroadcastTask extends CoordinatorTask {

    private Command finish;

    public FinishBroadcastTask(AbstractBalanceServer balanceServer, Command finish) {
        super(balanceServer);
        this.finish = finish;
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
            coordinatorMetaInfo.setLastBroadcastCommand(finish);
            balanceServer.getBalanceServerConfiguration().getCoordinator().finishRunning(balanceServer);
            //don't broadcast.
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer, "FinishBroadcastTask"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}