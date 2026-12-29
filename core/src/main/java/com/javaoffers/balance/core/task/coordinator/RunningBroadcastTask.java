package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

/**
 * all participant done Pending Command -> ShardingBroadcastTask->FinishBroadcastTask.
 *
 */
public class RunningBroadcastTask extends CoordinatorTask {

    public RunningBroadcastTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void work() {
        System.out.println("开始running broadcast : "+ getBalanceServer().getBalanceServerConfiguration().getCoordinatorId());
        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
            Command lastBroadcastCommand = coordinatorMetaInfo.getLastBroadcastCommand();
            boolean canRun = (lastBroadcastCommand == Command.FINISH_SHARDING
                    || lastBroadcastCommand == Command.FINISH_RUNNING_WORK_DONE)
                && !balanceServer.isWaitingBalanceTasks(WaitWorkDoneTask.class);
            if( !canRun ){
                System.out.println("running broadcast skip. the last command is not finish. lastBroadcastCommand:"+lastBroadcastCommand);
                return;
            }
            BalanceServerConfiguration serverConfiguration = balanceServer.getBalanceServerConfiguration();
            Coordinator coordinator = serverConfiguration.getCoordinator();
            coordinator.runningBroadcast(balanceServer);
            balanceServer.work(new TimeOutBroadcastCheckTask(balanceServer,
                            Command.RUNNING,
                            balanceServer.getSeq()),
                    TimeOutBroadcastCheckTask.WAITE_SECOND_30);
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer,"RunningBroadcastTask"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
