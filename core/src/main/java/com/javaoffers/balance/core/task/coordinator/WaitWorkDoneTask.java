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
            Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
            Collection<Command> values = onlineParticipantIds.values();
            for(Command cmd : values) {
                if(cmd == Command.WORKING && this.checkCount <= configuration.getWaitDoneLimit()){
                    this.checkCount++;
                    balanceServer.work(this, TimeOutBroadcastCheckTask.WAITE_SECOND_30);
                    return;
                }
            }
            balanceServer.work(new PendingBroadcastTask(balanceServer,"WaitWorkDoneTask"));
        }catch (BroadcastException e) {
            e.printStackTrace();
            balanceServer.work(new ConsistencyCheckTask(balanceServer,"ShardingBroadcastTask"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
