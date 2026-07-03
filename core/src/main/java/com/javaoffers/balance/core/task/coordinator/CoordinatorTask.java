package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.core.task.RestartTask;
import com.javaoffers.balance.spi.role.Role;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/29
 */
public abstract class CoordinatorTask extends BalanceTask {
    public CoordinatorTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        if(getBalanceServer().getRole() == Role.COORDINATOR){
            work();
        }
    }

    abstract void work();
}
