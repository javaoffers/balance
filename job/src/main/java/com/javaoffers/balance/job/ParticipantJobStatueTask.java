package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.ParticipantMetaInfo;
import com.javaoffers.balance.core.task.pariticipant.ParticipantTask;
import com.javaoffers.balance.spi.Command;

import java.util.List;

public class ParticipantJobStatueTask extends ParticipantTask {
    private JobStatue jobStatus;
    public ParticipantJobStatueTask(AbstractBalanceServer balanceServer, JobStatue jobStatus) {
        super(balanceServer);
        this.jobStatus = jobStatus;
    }

    @Override
    protected void work() {
        AbstractBalanceServer balanceServer = this.getBalanceServer();
        ParticipantMetaInfo participantMetaInfo = balanceServer.getParticipantMetaInfo();
        Command command = Command.RUNNING_WORK_DONE;
        if(!this.jobStatus.state) {
            participantMetaInfo.setLastFailShardingIds(jobStatus.getFailShardingNums());
        }
        participantMetaInfo.setCommand(command);
        balanceServer.updateParticipant(participantMetaInfo.toString());
    }
}
