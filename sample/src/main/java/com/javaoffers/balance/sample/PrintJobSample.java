package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.job.BalanceJob;
import com.javaoffers.balance.job.JobStatue;

import java.util.List;
import java.util.Map;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/8/26
 */
public class PrintJobSample implements BalanceJob {
    @Override
    public void prepare(String id, int shardingCount) {
        System.out.println("prepare started, the shardingCount are :"+shardingCount);
    }

    @Override
    public JobStatue job(String id,List<Integer> shardingNum) {
        System.out.println("分片ID为："+GsonUtils.gson.toJson(shardingNum));
        return JobStatue.done();
    }

    @Override
    public JobStatue recoup(String id,List<Integer> shardingNum) {
        System.out.println("开始补偿 ： "+ GsonUtils.toJson(shardingNum));
        return JobStatue.done();
    }

    @Override
    public void done(String id) {

    }

    @Override
    public void fail(String id, Map<Integer, String> failShardingNum) {

    }
}
