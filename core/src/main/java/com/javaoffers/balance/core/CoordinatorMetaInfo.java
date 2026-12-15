package com.javaoffers.balance.core;

import com.google.gson.Gson;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.partition.Partition;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * CoordinatorMetaInfo.
 */
public class CoordinatorMetaInfo {

    /**
     * server id.
     */
    private String coordinatorId;

    /**
     * ip or host of Coordinator.
     */
    private String host;

    /**
     * Advertisement serial number.
     * If the current role is COORDINATOR. This data is effective
     */
    private volatile long lastBroadcastSeq;

    /**
     * participantIds.
     * value The current status of the participants is recorded.
     * This state can be used to determine whether an ACK response is being made to the broadcast.
     * Command info only from participant response.
     */
    private volatile Map<String, Command> onlineParticipantIds = new HashMap<>();

    /**
     * key: shardingID.
     * value: participantID.
     * 当partition退出时，会同步更改此数据。 且退出的数据将会放入 lastFailShardingIds
     */
    private volatile Map<Integer, String> lastPartitionsDesignation = new HashMap<>();

    /**
     * Get participants for the final broadcast.
     * 此数据。只有在广播的时候才会更新。当一个参与者下线了。但是此时还没有广播。此数据依然会保留下线的参与者.
     * 属于最近一次广播参与者的快照.
     */
    private volatile Set<String> lastBroadcastPartitionIds = new HashSet<>();

    /**
     * command of last broadcast.
     * if {@link Command#FINISH} . don't broadcast. meant that it finish.
     */
    private volatile Command lastBroadcastCommand = Command.NODE ;

    /**
     * lastFailShardingIds  .
     * key: shardingId
     * value: participantId
     */
    private volatile Map<Integer,String> lastFailShardingIds = new HashMap<>();

    /**
        * 扩展的信息
        */
    private String extObj;

    @Override
    public String toString() {
        return GsonUtils.toJson(this);
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public void setCoordinatorId(String coordinatorId) {
        this.coordinatorId = coordinatorId;
    }

    public void setExtObj(String extObj){
        this.extObj = extObj;
    }

    public String getExtObj(){
        return this.extObj;
    }

    public Map<Integer, String> getLastPartitionsDesignation() {
        return Collections.unmodifiableMap(lastPartitionsDesignation);
    }

    public Command getLastBroadcastCommand() {
        return lastBroadcastCommand;
    }

    public void setLastBroadcastCommand(Command lastBroadcastCommand) {
        this.lastBroadcastCommand = lastBroadcastCommand;
    }

    public void setLastFailShardingIds(Map<Integer, String> lastFailShardingIds) {
        this.lastFailShardingIds = lastFailShardingIds;
    }

    public void setLastBroadcastSeq(long lastBroadcastSeq) {
        this.lastBroadcastSeq = lastBroadcastSeq;
    }

    public Map<String, Command> getOnlineParticipantIds() {
        return Collections.unmodifiableMap(onlineParticipantIds);
    }

    public void onlyDeleteOnlineParticipantId(String participantId){
        this.onlineParticipantIds.remove(participantId);
    }

    //一致性检查的的时候会调用此方法. 重置在线参与者信息
    public void setOnlineParticipantIds(Map<String, Command> onlineParticipantIds) {
        this.onlineParticipantIds = onlineParticipantIds;
    }

    //AccessParticipantAckTask 或 NewAddParticipantTask 会调用此方法.
    public void updateOnlineParticipantIds(String participantId, Command command){
        this.onlineParticipantIds.put(participantId, command);
    }

    //ParticipantExitTask
    public void removeOnlineParticipantId(String participantId){
        this.onlineParticipantIds.remove(participantId);
        Map<Integer, String> newLastPartitionsDesignation = new HashMap<>();
        this.lastPartitionsDesignation.forEach((shardingId, participantIdTmp)->{
            if(participantIdTmp.equals(participantId)){
                lastFailShardingIds.put(shardingId, participantIdTmp);
            }else{
                newLastPartitionsDesignation.put(shardingId, participantIdTmp);
            }
        });
        this.lastPartitionsDesignation = newLastPartitionsDesignation;
    }

    public Set<String> getLastBroadcastPartitionIds() {
        return Collections.unmodifiableSet(lastBroadcastPartitionIds);
    }

    public Set<Integer> getLastFailShardingIds() {
        return Collections.unmodifiableSet(lastFailShardingIds.keySet());
    }

    public void addLastFailShardingId(Integer shardingId, String participantId){
        this.lastFailShardingIds.put(shardingId, participantId);
    }

    public String getLastFailShardingParticipantId(Integer shardingId){
        return lastFailShardingIds.getOrDefault(shardingId,"NODE");
    }

    public void synLastBroadcastMetaInfo(BroadcastInfo broadcastInfo) {
        this.lastBroadcastCommand = broadcastInfo.getCommand();
        this.lastBroadcastSeq = broadcastInfo.getSeq();
        Map<String, List<Integer>> data = broadcastInfo.getData();
        HashMap<Integer, String> newDe = new HashMap<>();
        HashSet<String> lastBroadcastPartitionIds = new HashSet<>();
        data.forEach((key,list)->{
            for(Integer parId:list){
                newDe.put(parId, key);
            }
            lastBroadcastPartitionIds.add(key);
        });
        this.lastBroadcastPartitionIds = lastBroadcastPartitionIds;
        if(!newDe.isEmpty()){
            this.lastPartitionsDesignation = newDe;
            this.lastFailShardingIds.clear();
        }
    }
}
