package com.javaoffers.balance.job;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.ParticipantMetaInfo;
import com.javaoffers.balance.core.task.pariticipant.ParticipantTask;
import com.javaoffers.balance.spi.Command;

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
        switch (this.jobStatus){
            case DONE:
            case ERROR:
                command = Command.RUNNING_WORK_DONE;
                break;

        }
        participantMetaInfo.setCommand(command);
        balanceServer.updateParticipant(participantMetaInfo.toString());
    }
}
