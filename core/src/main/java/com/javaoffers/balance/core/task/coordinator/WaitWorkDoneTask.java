package com.javaoffers.balance.core.task.coordinator;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.CoordinatorMetaInfo;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;

import java.util.Collection;
import java.util.Map;

/**
 * 处理{@link com.javaoffers.balance.spi.Command#WORKING }.
 * 等待参与者完成工作任务。然后重新全局重新pending
 */
public class WaitWorkDoneTask extends CoordinatorTask{

    private volatile int checkCount = 0;

    public WaitWorkDoneTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    public WaitWorkDoneTask(AbstractBalanceServer balanceServer,int checkCount) {
        super(balanceServer);
        this.checkCount = checkCount;
    }

    @Override
    void work() {
        BalanceServerConfiguration configuration = getBalanceServer().getBalanceServerConfiguration();
        System.out.println("开始WaitWorkDone : "+ configuration.getCoordinatorId());

        AbstractBalanceServer balanceServer = getBalanceServer();
        try {
            CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
            Command broadcastCommand = coordinatorMetaInfo.getLastBroadcastCommand();

            if(broadcastCommand.isRunning() && this.checkCount <= configuration.getWaitDoneLimit()){
                this.checkCount++;
                balanceServer.work(this, TimeOutBroadcastCheckTask.WAITE_SECOND_30);
                return;
            }

            //超过 WaitDoneLimit 强制性pending. WaitDoneLimit 指在任务runing的过程中发生了分片事件。
            //但是需要保证runing运行完成后才能pending. 需要等待任务的最大时间。
            balanceServer.work(new PendingBroadcastTask(balanceServer,"WaitWorkDoneTask"));
        }catch (Exception e) {
            e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer,"ShardingBroadcastTask"));
        }
    }
}
