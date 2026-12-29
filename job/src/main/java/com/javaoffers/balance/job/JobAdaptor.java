package com.javaoffers.balance.job;

import com.javaoffers.balance.core.*;
import com.javaoffers.balance.core.task.coordinator.PendingBroadcastTask;
import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.spi.Broadcast;
import com.javaoffers.balance.spi.Command;
import com.javaoffers.balance.spi.exception.BroadcastException;
import com.javaoffers.balance.spi.role.Coordinator;
import com.javaoffers.balance.spi.role.Participant;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

/**
 * desc.
 * 既可以作为协调者，也可以作为参与者。但是二者只能为其一。作为一种代理。代替执行具体的逻辑
 * @author cao ming jie create by 2026/7/19
 */
public class JobAdaptor implements Coordinator<AbstractBalanceServer>, Participant<BroadcastInfo>, ServerRestartListener {

    private AbstractBalanceServer balanceServer;

    private Coordinator coordinator;

    private Participant participant;

    private BalanceJob balanceJob;

    private String cid;

    private String pid;

    private JobManager jobManager;

    private volatile JobFuture submit;

    private final JobBalanceStateInfo jobBalanceStateInfo = new JobBalanceStateInfo();

    //key: participantId. value: fail count
    private final Map<String, Integer> failParticipant = new HashMap<>();

    private volatile String curJobId;

    public JobAdaptor(AbstractBalanceServer balanceServer, BalanceJob balanceJob, JobManager jobManager) {
        this.balanceServer = balanceServer;
        this.participant = balanceServer.getBalanceServerConfiguration().getParticipant();
        this.coordinator = balanceServer.getBalanceServerConfiguration().getCoordinator();
        this.balanceJob = balanceJob;
        this.cid = balanceServer.getBalanceServerConfiguration().getCoordinatorId();
        this.pid = balanceServer.getBalanceServerConfiguration().getParticipantId();
        BalanceMetaInfo balanceMetaInfo = balanceServer.getBalanceServerConfiguration().getBalanceMetaInfo();
        this.jobManager = jobManager;
        this.jobBalanceStateInfo.setBalanceName(balanceMetaInfo.getBalanceName());
        this.balanceServer.addServerRestartListener(this);

    }

    public void init() {
        BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
        configuration.setCoordinator( this);
        configuration.setParticipant( this);
    }

    @Override
    public void pendingBroadcast(AbstractBalanceServer balanceServer) throws BroadcastException {
        this.coordinator.pendingBroadcast(balanceServer);
        JobBalanceConfig balanceMetaInfo = (JobBalanceConfig)balanceServer.getBalanceServerConfiguration().getBalanceMetaInfo();
        jobBalanceStateInfo.setCronExpression(balanceMetaInfo.getCronExpression());

    }

    @Override
    public void shardingBroadcast(AbstractBalanceServer balanceServer) throws BroadcastException {
        this.coordinator.shardingBroadcast(balanceServer);
    }

    @Override
    public void runningBroadcast(AbstractBalanceServer balanceServer) throws BroadcastException {
        BalanceServerConfiguration configuration = balanceServer.getBalanceServerConfiguration();
        //注意这里的shardingNum不能用config.shardingNum. running阶段一定要用shardingDone阶段完成的shardingNum.
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        int shardingNum = coordinatorMetaInfo.getLastPartitionsDesignation().size()
            + coordinatorMetaInfo.getLastFailShardingIds().size() ;
        curJobId = UUID.randomUUID().toString();
        this.balanceJob.prepare(curJobId, shardingNum);
        balanceServer.getCoordinatorMetaInfo().setExtObj(curJobId);
        this.coordinator.runningBroadcast(balanceServer);
        System.out.println("开始广播调度");
        jobBalanceStateInfo.setLastJobId(curJobId);
        jobBalanceStateInfo.setLastStartDateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        jobBalanceStateInfo.setShardingNum(shardingNum);
        jobBalanceStateInfo.setParticipantFailLimit(configuration.getParticipantFailLimit());
    }

    @Override
    public void finishRunning(AbstractBalanceServer balanceServer) {
        BalanceServerConfiguration balanceServerConfiguration = balanceServer.getBalanceServerConfiguration();
        jobBalanceStateInfo.setLastDoneDateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        Set<Integer> lastFailShardingIds = coordinatorMetaInfo.getLastFailShardingIds();
        try {
            if(!lastFailShardingIds.isEmpty()){
                jobBalanceStateInfo.incRecoupCount();
                //注意：这里会占用着线程. 任务调度目前设计的是串的.
                JobStatue job = this.balanceJob.recoup(curJobId, new ArrayList<>(lastFailShardingIds));
                if(!job.state){
                    List<Integer> failShardingNums = job.getFailShardingNums();
                    fail(failShardingNums, coordinatorMetaInfo);
                    jobBalanceStateInfo.setSuccess(false);
                    this.coordinator.failRunning(balanceServer);
                    return;
                }else{
                    //补偿成功。记录一下。表示分片本身的逻辑没有问题。可能是内部的环境问题。比如jdbc，redis等
                    Map<String, Command> onlineParticipantIds = coordinatorMetaInfo.getOnlineParticipantIds();
                    Map<Integer, String> lastPartitionsDesignation = coordinatorMetaInfo.getLastPartitionsDesignation();
                    for(Integer failShardingNum : lastFailShardingIds){
                        if(lastPartitionsDesignation.get(failShardingNum) != null){
                            failParticipant.merge(lastPartitionsDesignation.get(failShardingNum), 1, Integer::sum);
                        }
                    }
                    //剔除已经下线的。避免内存泄露
                    for(String failPId : new HashSet<>(failParticipant.keySet())){
                        if(!onlineParticipantIds.containsKey(failPId)){
                            failParticipant.remove(failPId);
                        }
                    }
                    //移除异常的
                    HashSet<String> copy = new HashSet<String>(failParticipant.keySet());
                    Map<String,  List<Integer>> removed = new HashMap<>();
                    for(String failPId: copy){
                        if(failParticipant.get(failPId) > balanceServerConfiguration.getParticipantFailLimit()){
                            failParticipant.remove(failPId);
                            removed.put(failPId, Collections.emptyList());
                        }
                    }
                    if(!removed.isEmpty()){
                        BroadcastInfo broadcastInfo = new BroadcastInfo(coordinatorMetaInfo.getCoordinatorId(),
                                                         removed, Command.NO_ACK_DOWN, balanceServer.getNextSeq());
                        noAckBroadcast(balanceServer, broadcastInfo);
                    }
                }
            }
            this.balanceJob.done(curJobId);
            jobBalanceStateInfo.setSuccess(true);
        }catch (Exception e){
            e.printStackTrace();
            jobBalanceStateInfo.setSuccess(false);
            jobBalanceStateInfo.setLastError(e.getMessage());
            fail(lastFailShardingIds, coordinatorMetaInfo);
            this.coordinator.failRunning(balanceServer);
            return;
        }finally {
            //clean
            coordinatorMetaInfo.setLastFailShardingIds(new HashMap<>());
            try{
                this.balanceServer.casUpdateParticipantNameSpace(this.balanceServer.getParticipantNameSpace(),
                                                                 GsonUtils.toJson(this.jobBalanceStateInfo));
            }catch(Exception e){
                //ignore
            }
        }
        this.coordinator.finishRunning(balanceServer);
        //表示此次任务执行完毕，清空curId.
        this.curJobId = null;

    }

    private void fail(Collection<Integer> failShardingNums, CoordinatorMetaInfo coordinatorMetaInfo) {
        HashMap<Integer, String> failInfo = new HashMap<>();
        for(Integer shardingId : failShardingNums){
            failInfo.put(shardingId, coordinatorMetaInfo.getLastFailShardingParticipantId(shardingId));
        }
        if(curJobId != null){
            this.balanceJob.fail(curJobId, failInfo);
        }
    }

    @Override
    public void failRunning(AbstractBalanceServer balanceServer) {
        CoordinatorMetaInfo coordinatorMetaInfo = balanceServer.getCoordinatorMetaInfo();
        try {
            Set<Integer> lastFailShardingIds = coordinatorMetaInfo.getLastFailShardingIds();
            fail(lastFailShardingIds, coordinatorMetaInfo);
            this.coordinator.failRunning(balanceServer);
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            //clean
            coordinatorMetaInfo.setLastFailShardingIds(new HashMap<>());
            //表示此次任务执行完毕，清空curId.
            this.curJobId = null;
        }

    }

    @Override
    public void noAckBroadcast(AbstractBalanceServer balanceServer, Broadcast broadcastInfo) {
        this.coordinator.noAckBroadcast(balanceServer, broadcastInfo);
    }

    @Override
    public Command accept(BroadcastInfo broadcast) {
        Command accept = this.participant.accept(broadcast);
        if (accept == Command.PENDING_DONE) {
            if(this.submit != null && !this.submit.isDone()){
                //任务没有执行完。但是收到协调者的停止命令。所以要给协调者同步正在执行中，请稍等.
                return Command.WORKING;
            }
        }
        return accept;
    }

    @Override
    public void postAccept(Command accept, BroadcastInfo broadcast) {
        if(accept == Command.RUNNING_STARTED) {
            //开始执行任务
            String jobId = broadcast.getExtObj();
            List<Integer> list = this.balanceServer.getParticipantMetaInfo().getShardingNums();
            ExecutorService executorService = this.jobManager.getExecutorService();
            JobFuture jobFuture = new JobFuture();
            this.submit = jobFuture;
            Future<?> future = executorService.submit(() -> {
                JobStatue job = null;
                try {
                    job = this.balanceJob.job(jobId, list);
                }catch (Exception e){
                    e.printStackTrace();
                    job = JobStatue.fail(list);
                }
                this.balanceServer.work(new ParticipantJobStatueTask(this.balanceServer, job, jobFuture));
            });
            this.submit.setFuture(future);
        }
    }

    @Override
    public void notify(AbstractBalanceServer balanceServer) {
        //服务重启要去掉调度.
        if(submit != null){
            submit.cancel();
        }
        submit = null;
    }
}
