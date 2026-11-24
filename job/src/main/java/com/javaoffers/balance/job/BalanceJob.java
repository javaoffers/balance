package com.javaoffers.balance.job;

import java.util.List;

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
     * 作业调度完成. 只有master job 才会被调用
     */
    public void done();

    /**
     * 整个调度分片全部失败.
     */
    public void fail();
}
