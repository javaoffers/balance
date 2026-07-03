package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

/**
 * DecideTask -> PendingBroadcastTask
 * TimeOutBroadcastTask -> PendingBroadcastTask
 */
public class PendingBroadcastTask extends CoordinatorTask {

    public PendingBroadcastTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void work() {
        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            BalanceServerConfiguration serverConfiguration = balanceServer.getBalanceServerConfiguration();
            Coordinator  coordinator = serverConfiguration.getCoordinator();
            coordinator.pendingBroadcast(balanceServer);
            balanceServer.work(new TimeOutBroadcastCheckTask(balanceServer,
                            Command.PENDING_DONE,
                            balanceServer.getSeq()),
                    TimeOutBroadcastCheckTask.WAITE_SECOND_30);
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}