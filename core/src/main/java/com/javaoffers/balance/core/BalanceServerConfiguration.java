package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.listener.CoordinatorListener;
import com.javaoffers.balance.spi.listener.ParticipantListener;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;

/**
 * BalanceServerConfiguration
 */
public class BalanceServerConfiguration {
    /**
     * nameSpace
     */
    private String nameSpace;

    /**
     * balanceId. The only one in the entire situation
     */
    private String balanceId;

    /**
     * balanceName.
     */
    private String balanceName;

    /**
     * coordinatorId. USUALLY as host or ip
     */
    private String coordinatorId;

    /**
     * participantId. USUALLY as host or ip
     */
    private String participantId;

    /**
     * coordinatorListener
     */
    private CoordinatorListener<CoordinatorMetaInfo> coordinatorListener;

    /**
     * participantListener
     */
    private ParticipantListener<ParticipantMetaInfo> participantListener;

    /**
     * coordinator.
     */
    private Coordinator coordinator;

    /**
     * participant
     */
    private Participant participant;

    /**
     * shardingNum.
     * if sharding num is -1. it means auto sharding num . eq participant nums.
     * if 0 . that mean invalid
     */
    private int shardingNum;

    /**
     * BalanceMetaInfo
     */
    private volatile BalanceMetaInfo balanceMetaInfo ;

    /**
     * 10 * 30s for WaitWorkDoneTask
     */
    private int waitDoneLimit ;

    /**
     * 达到此值，参与者将会自动退出. 任务参与者的状态是有问题的.
     */
    private int participantFailLimit = 2;

    /**
     * 监听/balance-server/xx
     */
    private AbstractServerListener serverListener;

    /**
     * 补偿策略
     */
    private Recoup recoup = Recoup.ALL;

    //BalanceServerConfiguration
    public  BalanceServerConfiguration(int shardingNum, String balanceId, String balanceName,
                                      String coordinatorId, String participantId,
                                      CoordinatorListener<CoordinatorMetaInfo> coordinatorListener,
                                      ParticipantListener<ParticipantMetaInfo> participantListener,
                                      BalanceCoordinator coordinator, BalanceParticipant participant, int waitDoneCount) {
        this.shardingNum = shardingNum;
        this.balanceId = balanceId;
        this.balanceName = balanceName;
        this.coordinatorId = coordinatorId;
        this.participantId = participantId;
        this.coordinatorListener = coordinatorListener;
        this.participantListener = participantListener;
        this.coordinator = coordinator;
        this.participant = participant;
        this.balanceMetaInfo = new BalanceMetaInfo();
        this.balanceMetaInfo.setBalanceName(this.balanceName);
        this.waitDoneLimit = waitDoneCount;
    }

    public BalanceServerConfiguration(int shardingNum, String balanceId,
                                      String coordinatorId, String participantId,
                                      CoordinatorListener<CoordinatorMetaInfo> coordinatorListener,
                                      ParticipantListener<ParticipantMetaInfo> participantListener,
                                      BalanceCoordinator coordinator, BalanceParticipant participant) {
        this(shardingNum,balanceId,balanceId,coordinatorId,participantId,coordinatorListener,
                participantListener,coordinator,participant, 10);
    }

    public BalanceServerConfiguration(int shardingNum, String balanceId, String balanceName,
                                      BalanceMetaInfo balanceMetaInfo,
                                      String coordinatorId, String participantId,
                                      CoordinatorListener<CoordinatorMetaInfo> coordinatorListener,
                                      ParticipantListener<ParticipantMetaInfo> participantListener,
                                      BalanceCoordinator coordinator, BalanceParticipant participant, int waitDoneCount) {
        this.shardingNum = shardingNum;
        this.balanceId = balanceId;
        this.balanceName = balanceName;
        this.coordinatorId = coordinatorId;
        this.participantId = participantId;
        this.coordinatorListener = coordinatorListener;
        this.participantListener = participantListener;
        this.coordinator = coordinator;
        this.participant = participant;
        this.balanceMetaInfo = balanceMetaInfo;
        this.balanceMetaInfo.setBalanceName(this.balanceName);
        this.waitDoneLimit = waitDoneCount;
    }

    public BalanceServerConfiguration(int shardingNum, String balanceId,
                                      BalanceMetaInfo balanceMetaInfo,
                                      String coordinatorId, String participantId,
                                      CoordinatorListener<CoordinatorMetaInfo> coordinatorListener,
                                      ParticipantListener<ParticipantMetaInfo> participantListener,
                                      BalanceCoordinator coordinator, BalanceParticipant participant) {
        this(shardingNum, balanceId, balanceId, balanceMetaInfo, coordinatorId,participantId,
                coordinatorListener,participantListener,coordinator,participant, 10);
    }

    public String getBalanceId() {
        return balanceId;
    }

    public String getBalanceName() {
        return balanceName;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public String getParticipantId() {
        return participantId;
    }

    public CoordinatorListener<CoordinatorMetaInfo> getCoordinatorListener() {
        return coordinatorListener;
    }

    public ParticipantListener<ParticipantMetaInfo> getParticipantListener() {
        return participantListener;
    }

    public Coordinator getCoordinator() {
        return coordinator;
    }

    public Participant getParticipant() {
        return participant;
    }

    public int getShardingNum() {
        return shardingNum;
    }

    public void setShardingNum(int shardingNum){
        this.shardingNum = shardingNum;
    }

    public void setCoordinator(Coordinator coordinator) {
        this.coordinator = coordinator;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public BalanceMetaInfo getBalanceMetaInfo() {
        return balanceMetaInfo;
    }

    public void setBalanceMetaInfo(BalanceMetaInfo balanceMetaInfo) {
        this.balanceMetaInfo = balanceMetaInfo;
    }

    public int getWaitDoneLimit() {
        return waitDoneLimit;
    }

    public String getNameSpace() {
        return nameSpace == null ? "" : this.nameSpace;
    }

    public void setNameSpace(String nameSpace) {
        this.nameSpace = nameSpace;
    }

    public int getParticipantFailLimit() {
        return participantFailLimit;
    }

    public void setParticipantFailLimit(int participantFailLimit) {
        this.participantFailLimit = participantFailLimit;
    }

    public void setServerListener(AbstractServerListener serverListener){
        this.serverListener = serverListener;
    }

    public AbstractServerListener getBalanceServerListener(){
        return this.serverListener;
    }

    public Recoup getRecoup() {
        return recoup;
    }

    public void setRecoup(Recoup recoup) {
        this.recoup = recoup;
    }
}
