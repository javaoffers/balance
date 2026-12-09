package com.javaoffers.balance.job;

import java.util.List;
import java.util.Map;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/7/19
 */
public interface BalanceJob {

    /**
     * 只有master job 才会被调用. 并且当 prepare 执行完才会执行job.
     * @param shardingCount 总分片数 0 ~ n-1
     */
    public void prepare(String id, int shardingCount);

    /**
     * 开始调度作业.
     * @param shardingNum 当前的作业数
     */
    public JobStatue job(String id, List<Integer> shardingNum);

    /**
     * 当有分片作业失败后会补偿调度作业. 补偿作业不保证幂等.
     * 比如：当一个mysql事物已经提交完成。还没有来得及通知zk已完成，进程退出了.
     * 协调者没有收到分片任务完成的通知，可能会进行补偿.
     * 只补偿一次。如果不成功则调用fail
     * @param shardingNum 当前的作业数
     */
    public JobStatue recoup(String id, List<Integer> shardingNum);

    /**
     * 作业调度完成. 只有master job 才会被调用
     */
    public void done(String id);

    /**
     * 整个调度任务没有完成，补偿任务也失败. .
     */
    public void fail(String id, Map<Integer, String> failShardingNum);
}
