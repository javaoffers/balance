package com.javaoffers.balance.core.task.pariticipant;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.core.BroadcastInfo;
import com.javaoffers.balance.core.ParticipantMetaInfo;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Participant;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * desc.
 * for role of participant
 * @author cao ming jie create by 2026/6/16
 */
public class ParticipantAckTask extends ParticipantTask {

    private static final Logger log = LoggerFactory.getLogger(ParticipantAckTask.class);

    private BroadcastInfo broadcastInfo;

    public ParticipantAckTask(AbstractBalanceServer balanceServer, BroadcastInfo broadcastInfo) {
        super(balanceServer);
        this.broadcastInfo = broadcastInfo;
    }

    @Override
    public void work() {
        System.out.println("开始 参与者 ack : "
                + getBalanceServer().getBalanceServerConfiguration().getCoordinatorId()
                + ":" + broadcastInfo.getSeq()
                +": "+ this.broadcastInfo.getCommand());

        AbstractBalanceServer balanceServer = this.getBalanceServer();

        //update seq
        if(!balanceServer.casBroadcastSeq(broadcastInfo.getSeq())){
            //if low seq. dont need to work job
            ParticipantMetaInfo participantMetaInfo = balanceServer.getParticipantMetaInfo();
            participantMetaInfo.setCommand(Command.LOW_SEQ);
            participantMetaInfo.setSeq(broadcastInfo.getSeq());
            HashMap<String, String> extra = new HashMap<>();
            extra.put(Command.LOW_SEQ.name(), String.valueOf(balanceServer.getSeq()));
            participantMetaInfo.setExtra(extra);
            balanceServer.updateParticipant(participantMetaInfo.toString());
            return;
        }

        //process command
        BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
        Participant participant = configuration.getParticipant();
        Command command = this.broadcastInfo.getCommand();
        Map<String, List<Integer>> data = this.broadcastInfo.getData();
        //ignore
        if(!data.containsKey(configuration.getParticipantId())){
            return;
        }
        List<Integer> shardingNums = data.get(configuration.getParticipantId());
        ParticipantMetaInfo participantMetaInfo = null;
        switch (command){
            case PENDING:
            case SHARDING:
            case RUNNING:

                Command accept = participant.accept(this.broadcastInfo);
                participantMetaInfo = balanceServer.getParticipantMetaInfo();
                participantMetaInfo.setFailShardingNums(Collections.emptyList());
                if(command == Command.SHARDING){
                    participantMetaInfo.setPartitionsDesignation(shardingNums);
                }
                participantMetaInfo.setCommand(accept);
                participantMetaInfo.setSeq(broadcastInfo.getSeq());
                balanceServer.updateParticipant(participantMetaInfo.toString());
                participant.postAccept(accept, this.broadcastInfo);
                break;
            case NO_ACK_DOWN:
                participantMetaInfo = balanceServer.getParticipantMetaInfo();
                participantMetaInfo.setCommand(command);
                participantMetaInfo.setSeq(broadcastInfo.getSeq());
                //记录一下失败的快照。快照删除的时机是 session 退出的时候。
                balanceServer.createFailDown(balanceServer.getFailDownNameSpace()
                                             + "/" + configuration.getParticipantId() ,
                                             GsonUtils.toJson(participantMetaInfo));
                //清空执行数据. 不在处理任何分片.
                participantMetaInfo.setFailShardingNums(Collections.emptyList());
                participantMetaInfo.setPartitionsDesignation(new ArrayList<>());
                balanceServer.updateParticipant(participantMetaInfo.toString());
                //下线. 协调者会感知，并且重新分片执行调度.
                balanceServer.deleteParticipant(balanceServer.getParticipantId());

                break;
            default:
                log.info("ignore command : {}", GsonUtils.gson.toJson(this.broadcastInfo));
        }


    }

//    public String failDownMetaInfo(ParticipantMetaInfo participantMetaInfo){
//        if(participantMetaInfo == null){
//            return "";
//        }
//        GsonUtils.toJson(participantMetaInfo)
//    }
}
