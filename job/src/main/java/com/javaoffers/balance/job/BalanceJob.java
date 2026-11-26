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
    public void prepare(int shardingCount);

    /**
     * 开始调度作业.
     * @param shardingNum 当前的作业数
     */
    public JobStatue job(List<Integer> shardingNum);

    /**
     * 当有分片作业失败后会补偿调度作业.
     * 只补偿一次。如果不成功则调用fail
     * @param shardingNum 当前的作业数
     */
    public JobStatue recoup(List<Integer> shardingNum);

    /**
     * 作业调度完成. 只有master job 才会被调用
     */
    public void done();

    /**
     * 整个调度任务没有完成，补偿任务也失败. .
     */
    public void fail(Map<Integer, String> failShardingNum);
}
