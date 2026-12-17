package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.ParticipantMetaInfo;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.core.task.pariticipant.ParticipantTask;
import com.javaoffers.balance.spi.Command;

import java.util.List;

public class ParticipantJobStatueTask extends ParticipantTask {
    private JobStatue jobStatus;
    private JobFuture jobFuture;
    public ParticipantJobStatueTask(AbstractBalanceServer balanceServer, JobStatue jobStatus, JobFuture jobFuture) {
        super(balanceServer);
        this.jobStatus = jobStatus;
        this.jobFuture = jobFuture;
    }

    @Override
    protected void work() {

        AbstractBalanceServer balanceServer = this.getBalanceServer();
        ParticipantMetaInfo participantMetaInfo = balanceServer.getParticipantMetaInfo();
        Command command = Command.RUNNING_WORK_DONE;
        if(!this.jobStatus.state) {
            participantMetaInfo.setFailShardingNums(jobStatus.getFailShardingNums());
        }
        participantMetaInfo.setCommand(command);
        //更新通知完成任务.
        boolean state = balanceServer.updateParticipant(participantMetaInfo.toString());
        if(!state) {
            balanceServer.work(new ConsistencyCheckTask(balanceServer,"ParticipantJobStatueTask"));
            //网络有波动但是会话没有断开，2秒之后重试.
            balanceServer.work(this, 2);
            return;
        }
        jobFuture.done();
    }
}
