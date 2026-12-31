package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

/**
 * DecideTask -> PendingBroadcastTask
 * TimeOutBroadcastTask -> PendingBroadcastTask
 */
public class PendingBroadcastTask extends CoordinatorTask {
    private String from;
    public PendingBroadcastTask(AbstractBalanceServer balanceServer,String from) {
        super(balanceServer);
        this.from = from;
    }

    @Override
    public void work() {
        System.out.println(from+": 开始pending : "+ getBalanceServer().getBalanceServerConfiguration().getCoordinatorId());
        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            BalanceServerConfiguration serverConfiguration = balanceServer.getBalanceServerConfiguration();
            Coordinator  coordinator = serverConfiguration.getCoordinator();
            //pending时要做校验。在running阶段是不允许pending的。需要等到任务结束后才能pending.
            CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
            Command broadcastCommand = coordinatorMetaInfo.getLastBroadcastCommand();
            if(broadcastCommand.isRunning()){
                //不允许pending. 但是pending不能丢失. 等待running运行完再
                balanceServer.work(new WaitWorkDoneTask(balanceServer, TimeOutBroadcastCheckTask.WAITE_SECOND_30));
                return;
            }

            coordinator.pendingBroadcast(balanceServer);
            balanceServer.work(new TimeOutBroadcastCheckTask(balanceServer,
                            Command.PENDING,
                            balanceServer.getSeq()),
                    TimeOutBroadcastCheckTask.WAITE_SECOND_30);
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer,"PendingBroadcastTask"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
