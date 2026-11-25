package com.javaoffers.balance.job;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JobStatue {
    private final static JobStatue DONE  = new JobStatue();

    /**
     * 是否执行成功
     */
    boolean state = true;

    /**
     * 任务执行失败时，可以指定失败分片。这样协调者可以进行补偿.
     */
    private List<Integer> failShardingNums = Collections.EMPTY_LIST;

    private JobStatue(){}

    public static JobStatue done(){
        return DONE;
    }

    public static JobStatue fail(List<Integer> shardingNums) {
        JobStatue jobStatue = fail();
        jobStatue.state = false;
        jobStatue.failShardingNums = shardingNums;
        return jobStatue;
    }

    public static JobStatue fail() {
        JobStatue jobStatue = new JobStatue();
        jobStatue.state = false;
        jobStatue.failShardingNums = new ArrayList<>();
        return jobStatue;
    }

    public List<Integer> getFailShardingNums() {
        return this.failShardingNums;
    }
}
