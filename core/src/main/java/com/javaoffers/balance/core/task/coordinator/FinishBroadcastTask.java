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
            //如果已经是最终状态了。就不允许重重执行。保证一次作业中，最终状态只能执行一次
            if(finish == coordinatorMetaInfo.getLastBroadcastCommand()){
                return;
            }
            if(finish == Command.FINISH_RUNNING_WORK_DONE ){
                balanceServer.getBalanceServerConfiguration().getCoordinator().finishRunning(balanceServer);
            }else if (finish == Command.FAIL_RUNNING_WORK_DONE){
                balanceServer.getBalanceServerConfiguration().getCoordinator().failRunning(balanceServer);
            }
            coordinatorMetaInfo.setLastBroadcastCommand(finish);
            //don't broadcast.
        }catch (BroadcastException e) {
           e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer, "FinishBroadcastTask"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
