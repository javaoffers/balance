package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.utils.GsonUtils;
import com.javaoffers.balance.job.BalanceJob;
import com.javaoffers.balance.job.CronJobManager;
import com.javaoffers.balance.job.CronJobSchedule;
import com.javaoffers.balance.job.JobStatue;
import com.javaoffers.balance.support.zk.ZookeeperBalanceCoordinator;
import com.javaoffers.balance.support.zk.ZookeeperBalanceParticipant;
import com.javaoffers.balance.support.zk.ZookeeperBalanceServer;
import org.apache.curator.framework.CuratorFramework;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class CronJobManagerSample {

    public static void main(String[] args) throws Exception {
        CuratorFramework curatorFramework = ZookeeperBalanceServerSample.getCuratorFramework();
        curatorFramework.start();
        String id = UUID.randomUUID().toString();
        System.out.println("ID==>"+id);
        ZookeeperBalanceServer zookeeperBalanceServer =
                new ZookeeperBalanceServer("BalanceJobImpl", curatorFramework,
                        20, id, new ZookeeperBalanceCoordinator(),
                        new ZookeeperBalanceParticipant());

        CronJobManager cronJobManager = new CronJobManager(zookeeperBalanceServer, new BalanceJobImpl(), "0 0/1 * * * ?");

        ZookeeperBalanceServer zookeeperBalanceServer2 =
                new ZookeeperBalanceServer("BalanceJobImpl2", curatorFramework,
                        20, id, new ZookeeperBalanceCoordinator(),
                        new ZookeeperBalanceParticipant());

        CronJobManager cronJobManager2 = new CronJobManager(zookeeperBalanceServer2, new BalanceJobImpl2(), "5 0/1 * * * ?");


        CronJobSchedule cronJobSchedule = new CronJobSchedule();
        cronJobSchedule.addCronJobManager(cronJobManager);
        cronJobSchedule.addCronJobManager(cronJobManager2);
        cronJobSchedule.start();

        System.out.printf("========》started");

        Thread.currentThread().join();
    }

    public static class BalanceJobImpl implements BalanceJob {

        @Override
        public void prepare(int shardingCount) {
            System.out.println("BalanceJobImpl:执行 prepare ----->" + shardingCount +" : "+ new Date());
        }

        @Override
        public JobStatue job(List<Integer> shardingNum) {
            System.out.println("BalanceJobImpl:执行job "+GsonUtils.toJson(shardingNum));
            return JobStatue.DONE;
        }
    }

    public static class BalanceJobImpl2 implements BalanceJob {

        @Override
        public void prepare(int shardingCount) {
            System.out.println("BalanceJobImpl2:执行 prepare ----->" + shardingCount);
        }

        @Override
        public JobStatue job(List<Integer> shardingNum) {
            System.out.println("BalanceJobImpl2:执行job "+GsonUtils.toJson(shardingNum));
            return JobStatue.DONE;
        }
    }
}

