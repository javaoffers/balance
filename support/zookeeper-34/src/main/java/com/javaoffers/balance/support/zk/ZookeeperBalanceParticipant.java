package com.javaoffers.balance.support.zk;

import com.javaoffers.balance.core.BalanceParticipant;
import com.javaoffers.balance.core.BroadcastInfo;
import com.javaoffers.balance.spi.Command;

public class ZookeeperBalanceParticipant extends BalanceParticipant {

    public Command accept(BroadcastInfo broadcast) {
        Command command = null;
        switch (broadcast.getCommand()){
            case PENDING:
                command = Command.PENDING_DONE;
                break;
            case SHARDING:
                command = Command.SHARDING_DONE;
                break;
            case RUNNING:
                command = Command.RUNNING_STARTED;
        }
        System.out.println("协调者接受命令："+broadcast.toString() + " 响应命令："+command);
        return command;
    }

}
