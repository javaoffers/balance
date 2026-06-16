package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.BroadcastInfo;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Participant;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/6/16
 */
public class AckTask extends BalanceTask{

    private BroadcastInfo broadcastInfo;


    public AckTask(AbstractBalanceServer balanceServer, BroadcastInfo broadcastInfo) {
        super(balanceServer);
        this.broadcastInfo = broadcastInfo;
    }

    @Override
    public void run() {
        AbstractBalanceServer balanceServer = this.getBalanceServer();
        BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
        Participant<String> participant = configuration.getParticipant();
        Command command = this.broadcastInfo.getCommand();
        switch (command){
            case PENDING:
                participant.accept();
                break;
            case RUNNING:
                break;
        }


    }
}
