package com.javaoffers.balance.core.task.pariticipant;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.spi.role.Role;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/29
 */
public abstract class ParticipantTask extends BalanceTask {
    public ParticipantTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        if(getBalanceServer().getRole()== Role.PARTICIPANT){
            work();
        }
    }

    protected abstract void work();
}
