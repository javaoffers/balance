package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.job.BalanceJob;
import com.javaoffers.balance.job.CronJobManager;
import com.javaoffers.balance.job.JobStatue;
import com.javaoffers.balance.support.zk.ZookeeperBalanceCoordinator;
import com.javaoffers.balance.support.zk.ZookeeperBalanceParticipant;
import com.javaoffers.balance.support.zk.ZookeeperBalanceServer;
import org.apache.curator.framework.CuratorFramework;

import java.util.List;
import java.util.UUID;

public class CronJobManagerSample {

    public static void main(String[] args) throws Exception {
        CuratorFramework curatorFramework = ZookeeperBalanceServerSample.getCuratorFramework();
        curatorFramework.start();
        String id = UUID.randomUUID().toString();
        System.out.println("ID==>"+id);
        ZookeeperBalanceServer zookeeperBalanceServer =
                new ZookeeperBalanceServer(curatorFramework,
                        20, id, new ZookeeperBalanceCoordinator(),
                        new ZookeeperBalanceParticipant());

        CronJobManager cronJobManager = new CronJobManager(zookeeperBalanceServer,
                new BalanceJobImpl(), "0 0/1 * * * ?");
        cronJobManager.start();

        System.out.printf("========》started");

        Thread.currentThread().join();
    }

    public static class BalanceJobImpl implements BalanceJob {

        @Override
        public void prepare(int shardingCount) {
            System.out.println("BalanceJobImpl:执行 prepare ----->");
        }

        @Override
        public JobStatue job(List<Integer> shardingNum) {
            System.out.println("BalanceJobImpl:执行job "+GsonUtils.toJson(shardingNum));
            return JobStatue.DONE;
        }
    }
}

