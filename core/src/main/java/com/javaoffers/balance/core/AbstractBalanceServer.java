package com.javaoffers.balance.core;

import com.google.gson.Gson;
import com.javaoffers.balance.core.task.BalanceTask;
import com.javaoffers.balance.core.task.ConsistencyCheckTask;
import com.javaoffers.balance.core.task.ServerRestartListenerTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.core.utils.NetUtils;
import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.role.Role;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * AbstractBalanceServer.
 * struct:
 *  /balance-server/balanceId-xx/coordinator
 *  /balance-server/balanceId-xx/participants
 *  /balance-server/balanceId-xx/participants/participant-instance-id
 *
 *
 */
public abstract class AbstractBalanceServer implements BalanceServer<String> {
    public static final String BALANCE_SERVER = "/balance-server/";
    public static final String COORDINATOR_S = "coordinator";
    public static final String PARTICIPANTS_S = "participants";
    public static final String FAIL_DOWN_S = "faildowns";

    /**
     * Configuration information.
     */
    private BalanceServerConfiguration balanceServerConfiguration;

    /**
     * Current service roles
     */
    private volatile Role role = Role.NODE;

    /**
     * broadcast seq . Atomic increase.
     */
    private final AtomicLong seq = new AtomicLong(0);

    /**
     * BalanceNameSpace
     * /balance-server/balanceId-xx/
     */
    private String balanceNameSpace;

    /**
     * ParticipantNameSpace
     * /balance-server/balanceId-xx/participants
     */
    private String participantNameSpace;

    /**
     * /balance-server/balanceId-xx/faildowns
     */
    private String failDownNameSpace;

    /**
     *  participantId
     *  /balance-server/balanceId-xx/participants/participantId
     */
    private String participantId;

    /**
     * CoordinatorNameSpace.
     * /balance-server/balanceId-xx/coordinator.
     * Only true coordinators can use it.
     */
    private String coordinatorNameSpace;

    /**
     * consistencyCheckExecutor.
     * Responsible for checking the status of the entire cluster。
     * Any processing is executed by workExecutor. Include listener processing.
     * so No concurrency issues will occur for this balance server.
     */
    private volatile ScheduledThreadPoolExecutor workExecutor ;

    /**
     * coordinatorMetaInfo. Only if the current role is COORDINATOR will have this data
     */
    private volatile CoordinatorMetaInfo coordinatorMetaInfo;

    /**
     * participantMetaInfo. Only if the current role is PARTICIPANT will have this data
     */
    private volatile ParticipantMetaInfo participantMetaInfo;

    /**
     * 统计超时次数
     * TimeOutBroadcastCheckTask
     */
    private AtomicInteger timeOutCounter = new AtomicInteger(0);

    /**
     * is start
     */
    private volatile boolean start;

    /**
     * 开始监听.
     */
    private volatile boolean startConfigServerListener;

    /**
     * 每次重启的时候执行监听器
     */
    private final List<ServerRestartListener> restartListeners = new CopyOnWriteArrayList<>();

    public AbstractBalanceServer(BalanceServerConfiguration balanceServerConfiguration) {
        this.balanceServerConfiguration = balanceServerConfiguration;
    }

    /**
     * start balance server
     */
    public synchronized void start() {
        //start
        this.start = true;

        if (this.balanceServerConfiguration == null) {
            throw new IllegalStateException("balanceServerConfiguration is null");
        }

        //Initialize the balanceID namespace
        createBalance(this.balanceServerConfiguration.getNameSpace(),
                this.balanceServerConfiguration.getBalanceId(), GsonUtils.toJson(balanceServerConfiguration.getBalanceMetaInfo()));

        //Start trying to join the cluster as coordinator
        boolean coordinator = tryAsCoordinator();

        //Start trying to join the cluster as participant
        System.out.println("协调者是否创建成功："+coordinator + ": "+this.balanceServerConfiguration.getCoordinatorId());
        if(!coordinator) {
            System.out.println("====》 尝试创建参与者 : "+this.balanceServerConfiguration.getCoordinatorId());
            //Give enough time to create a coordinator
            sleep();
            //set role
            role = Role.PARTICIPANT;
            //clean Coordinator
            cleanCoordinator();
            //start trying to join the cluster as participant
            tryAsParticipant();
            //listen Coordinator
            listenerCoordinator(this.balanceServerConfiguration.getCoordinatorListener());
        }

        if(!startConfigServerListener){
            startConfigServerListener = true;
            listenerServer();
        }

        //Initiate final consistency checks
        doWork();
    }

    /**
     * WORK TASK
     * @param balanceTask bt
     */
    public void work(BalanceTask balanceTask){
        if(workExecutor == null) {
            return;
        }
        workExecutor.submit(balanceTask);
    }

    public int addTimeOutCount(){
        return timeOutCounter.incrementAndGet();
    }

    /**
     * WORK TASK.
     * @param balanceTask bt
     * @param waitSecond ws.
     */
    public void work(BalanceTask balanceTask, int waitSecond){
        if(workExecutor == null) {
            return;
        }
        workExecutor.schedule(balanceTask, waitSecond, TimeUnit.SECONDS);
    }

    private void doWork() {
        while (workExecutor != null && !workExecutor.isShutdown()) {
            workExecutor.shutdownNow();
        }
        workExecutor = new ScheduledThreadPoolExecutor(1);
        workExecutor.submit(new ServerRestartListenerTask(this));
        workExecutor.submit(new ConsistencyCheckTask(this, "Server"));
    }

    /**
     * Create participant information
     */
    private void tryAsParticipant() {

        //Check if you are a participant
        boolean pc = checkIsParticipant();
        if(pc){
            return;
        }

        this.participantMetaInfo = new ParticipantMetaInfo();
        this.participantMetaInfo.setHost(NetUtils.getIp());
        this.participantMetaInfo.setParticipantId(this.getBalanceServerConfiguration().getParticipantId());

        //create Participant
        createParticipant(this.participantId, participantMetaInfo.toString());

    }

    private  boolean checkIsParticipant(){
        String pc = this.syncParticipantMetaInfo();
        if(pc == null || this.participantMetaInfo == null){
            return false;
        }
        ParticipantMetaInfo participantMetaInfo = GsonUtils.gson.fromJson(pc, ParticipantMetaInfo.class);
        try {
            return participantMetaInfo.getParticipantId().equalsIgnoreCase(this.participantMetaInfo.getParticipantId());
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }

    }


    @Override
    public boolean createBalance(String nameSpace, String balanceId, String data) {
        // /balance-server/balanceId-xx
        this.balanceNameSpace = nameSpace + BALANCE_SERVER + balanceId;
        //create /balance-server/balanceId-xx/coordinator
        this.coordinatorNameSpace = this.balanceNameSpace + "/"+ COORDINATOR_S;
        //create /balance-server/balanceId-xx/participants
        this.participantNameSpace = this.balanceNameSpace + "/"+ PARTICIPANTS_S;
        //create /balance-server/balanceId-xx/fail_downs
        this.failDownNameSpace = this.balanceNameSpace + "/" + FAIL_DOWN_S;

        //participantId : create /balance-server/balanceId-xx/participants/xxx
        this.participantId = this.participantNameSpace+"/"+this.balanceServerConfiguration.getParticipantId();

        //create /balance-server/balanceId-xx/
        createBalanceNameSpace(this.balanceNameSpace, data);
        //create ParticipantNameSpace
        createParticipantNameSpace(this.participantNameSpace);
        //create failDownNameSpace
        createFailDownNameSpace(this.failDownNameSpace);

        sleep();

        return true;
    }

    /**
     * Start trying to join the cluster as coordinator
     */
    private boolean tryAsCoordinator() {

        CoordinatorMetaInfo coordinatorMetaInfo = new CoordinatorMetaInfo();
        coordinatorMetaInfo.setHost(this.getBalanceServerConfiguration().getCoordinatorId());
        coordinatorMetaInfo.setCoordinatorId(this.getBalanceServerConfiguration().getCoordinatorId());
        //init
        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),new HashMap<>(), Command.NODE, getNextSeq());

        //check is coordinator
        boolean coor = checkIsCoordinator();
        if(coor) {
            return coor;
        }

        //Competition coordinator node
        boolean ok = createCoordinator(this.coordinatorNameSpace, broadcastInfo.toString());

        //If the coordinator succeeds then to Listens
        if (ok) {
            //lean participant content when participant become to coordinator
            cleanParticipant();

            this.coordinatorMetaInfo = coordinatorMetaInfo;

            //listenParticipant
            listenerParticipant(this.balanceServerConfiguration.getParticipantListener());

            //role
            System.out.println("设置为协调者："+this.getBalanceServerConfiguration().getCoordinatorId());
            this.role = Role.COORDINATOR;

            //同步整个集群中最大的maxSeq + 256
            seq.set(this.synMaxBroadcastSeq() + 256);
        }

        return ok;
    }

    private boolean checkIsCoordinator() {
        if(this.coordinatorMetaInfo == null){
            return false;
        }
        String mi = syncCoordinatorId();
        if(mi==null){
            return false;
        }
        CoordinatorMetaInfo scm = GsonUtils.gson.fromJson(mi, CoordinatorMetaInfo.class);

        return this.coordinatorMetaInfo.getCoordinatorId().equalsIgnoreCase(scm.getCoordinatorId());
    }

    /**
     * update Coordinator
     * @param data data
     * @return bool
     */
    public void updateCoordinator( String data) {
        if(!updateCoordinator(this.coordinatorNameSpace, data)){
            work(new ConsistencyCheckTask(this,"updateCoordinator failed"));
        };
    }

    /**
     * cas update seq
     * @param newSeq
     */
    public boolean casBroadcastSeq(long newSeq){
        boolean success = false;
        long oldSeq = this.seq.get();
        if(newSeq > oldSeq){
            success = this.seq.compareAndSet(oldSeq, newSeq);
        }
        return success;
    }

    /**
     * updateParticipant
     * @param data data
     * @return
     */
    public boolean updateParticipant(String data){
        boolean suc = updateParticipant(this.participantId, data);
        if(!suc) {
            work(new ConsistencyCheckTask(this,"updateCoordinator failed"));
        }
        return suc;
    }

    public BalanceServerConfiguration getBalanceServerConfiguration() {
        return balanceServerConfiguration;
    }

    public Role getRole() {
        return role;
    }

    public long getSeq() {
        return seq.get();
    }

    public long getNextSeq() {
        return seq.incrementAndGet();
    }

    public String getBalanceNameSpace() {
        return balanceNameSpace;
    }

    public String getParticipantNameSpace() {
        return participantNameSpace;
    }

    public String getFailDownNameSpace(){
        return this.failDownNameSpace;
    }

    public String getCoordinatorNameSpace() {
        return coordinatorNameSpace;
    }

    public CoordinatorMetaInfo getCoordinatorMetaInfo() {
        return coordinatorMetaInfo;
    }

    public ParticipantMetaInfo getParticipantMetaInfo() {
        return participantMetaInfo;
    }
    /**
     *  clean Participant.
     */
    public void cleanParticipant() {
        this.participantMetaInfo = null;
        this.deleteParticipant(this.participantId);
        this.cleanAllListener();
    }

    /**
     * clean Coordinator.
     */
    public void cleanCoordinator(){
        this.coordinatorMetaInfo = null;
        this.cleanAllListener();
    }

    public String getParticipantId() {
        return participantId;
    }

    private void sleep(){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isStart() {
        return start;
    }

    public void addServerRestartListener(ServerRestartListener listener){
        this.restartListeners.add(listener);
    }

    public List<ServerRestartListener> getRestartListenersOnlyRead(){
        return Collections.unmodifiableList(restartListeners);
    }

    public boolean isWaitingBalanceTasks(Class balanceTask){
        if(this.workExecutor != null
           && this.workExecutor.getQueue() != null
           && !this.workExecutor.getQueue().isEmpty()) {
            //copy
            ArrayList list = new ArrayList(this.workExecutor.getQueue());
            for(Object o : list) {
                try {
                    Field callable = FutureTask.class.getDeclaredField("callable");
                    callable.setAccessible(true);
                    Object callableValue = callable.get(o);
                    Field task = callableValue.getClass().getDeclaredField("task");
                    task.setAccessible(true);
                    Object value = task.get(callableValue);
                    if(value.getClass() == balanceTask){
                        return true;
                    }
                } catch (Exception e) {
                    //ignore
                }


            }
        }
        return false;
    }

    /**
     * Obtain the largest serial number from the global system.
     *
     * @return seq
     */
    public abstract long synMaxBroadcastSeq();

    /**
     * create /balance-server/balanceId-xx/
     * @param balanceId balanceId-xx
     * @param data data
     */
    public abstract void createBalanceNameSpace(String balanceId, String data);

    /**
     * update /balance-server/balanceId-xx/
     * @param balanceId balanceId-xx
     * @param data data
     */
    public abstract void casUpdateBalanceNameSpace(String balanceId, String data);

    /**
     * update /balance-server/balanceId-xx/participants
     * @param participantSpace balanceId-xx
     * @param data data
     */
    public abstract void casUpdateParticipantNameSpace(String participantSpace, String data);

    /**
     * create /balance-server/balanceId-xx/participants
     * @param participantId participantId-xx
     */
    public abstract void createParticipantNameSpace(String participantSpace);

    /**
     * create /balance-server/balanceId-xx/participants
     * @param participantId participantId-xx
     */
    public abstract void createFailDownNameSpace(String failDownNameSpace);


}
