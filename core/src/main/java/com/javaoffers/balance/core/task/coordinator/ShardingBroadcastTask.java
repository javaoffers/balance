package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

/**
 * all participant done Pending Command -> ShardingBroadcastTask
 */
public class ShardingBroadcastTask extends CoordinatorTask {

    public ShardingBroadcastTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void work() {
        System.out.println("开始sharding : "+ getBalanceServer().getBalanceServerConfiguration().getCoordinatorId());

        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            BalanceServerConfiguration serverConfiguration = balanceServer.getBalanceServerConfiguration();
            Coordinator  coordinator = serverConfiguration.getCoordinator();
            coordinator.shardingBroadcast(balanceServer);
            balanceServer.work(new TimeOutBroadcastCheckTask(balanceServer,
                            Command.SHARDING_DONE,
                            balanceServer.getSeq()),
                    TimeOutBroadcastCheckTask.WAITE_SECOND_30);
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer,"ShardingBroadcastTask"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}