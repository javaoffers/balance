package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceCoordinator;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.BroadcastInfo;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;

import java.util.List;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/7/19
 */
public class JobAdaptor implements Coordinator<AbstractBalanceServer>,
        Participant<BroadcastInfo>{

    private BalanceCoordinator coordinator;

    private Participant participant;

    private BalanceJob balanceJob;

    private String cid;

    private String pid;

    public JobAdaptor(AbstractBalanceServer balanceServer, BalanceJob balanceJob) {
        this.participant = balanceServer.getBalanceServerConfiguration().getParticipant();
        this.coordinator = (BalanceCoordinator)balanceServer.getBalanceServerConfiguration().getCoordinator();
        coordinator.setBroadcastInfoConsumer(broadcastInfo -> {

        });
        this.balanceJob = balanceJob;
    }

    @Override
    public void pendingBroadcast(AbstractBalanceServer balanceServer) throws BroadcastException {
        this.coordinator.pendingBroadcast(balanceServer);
    }

    @Override
    public void shardingBroadcast(AbstractBalanceServer balanceServer) throws BroadcastException {
        this.coordinator.shardingBroadcast(balanceServer);
    }

    @Override
    public void runningBroadcast(AbstractBalanceServer balanceServer) throws BroadcastException {
        BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
        int shardingNum = configuration.getShardingNum();
        this.balanceJob.prepare(shardingNum);
        this.coordinator.runningBroadcast(balanceServer);
    }

    @Override
    public Command accept(BroadcastInfo broadcast) {
        Command accept = this.participant.accept(broadcast);
        if(accept == Command.RUNNING_DONE){
            List<Integer> list = broadcast.getData().get(this.pid);
            this.balanceJob.job(list);
        }
        return accept;
    }

}
