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
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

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
                        -2, id, new ZookeeperBalanceCoordinator(),
                        new ZookeeperBalanceParticipant());

        CronJobManager cronJobManager2 = new CronJobManager(zookeeperBalanceServer2, new BalanceJobImpl2(), "5 0/1 * * * ?");


        CronJobSchedule cronJobSchedule = new CronJobSchedule();
//        cronJobSchedule.addCronJobManager(cronJobManager);
        cronJobSchedule.addCronJobManager(cronJobManager2);
        cronJobSchedule.start();

        System.out.println("========》started");

        Thread.currentThread().join();
    }

    public static class BalanceJobImpl implements BalanceJob {

        @Override
        public void prepare(String id, int shardingCount) {
            System.out.println(id+"BalanceJobImpl:执行 prepare ----->" + shardingCount +" : "+ new Date());
            try {
                //模拟业务耗时
                Thread.sleep(15000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public JobStatue job(String id,List<Integer> shardingNum) {
            System.out.println(id+"BalanceJobImpl:执行job "+GsonUtils.toJson(shardingNum)  +" : "+ new Date());
            return JobStatue.done();
        }

        @Override
        public JobStatue recoup(String id, List<Integer> shardingNum) {
            System.out.println(id+"开始补偿 ： "+ GsonUtils.toJson(shardingNum));
            return JobStatue.done();
        }

        @Override
        public void done(String id) {
            System.out.println(id+"BalanceJobImpl:执行done "+" : "+ new Date());
        }

        @Override
        public void fail(String id, Map<Integer, String> failShardingNum) {

        }
    }

    public static class BalanceJobImpl2 implements BalanceJob {

        @Override
        public void prepare(String id, int shardingCount) {
            System.out.println(id+"BalanceJobImpl2:执行 prepare start ----->" + shardingCount  +" : "+ new Date());
            try {
                //模拟业务耗时
                Thread.sleep(15000);
                System.out.println(id+"BalanceJobImpl2:执行 prepare done----->" + shardingCount  +" : "+ new Date());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public JobStatue job(String id, List<Integer> shardingNum) {
            System.out.println(id+"BalanceJobImpl2:执行job start "+GsonUtils.toJson(shardingNum)  +" : "+ new Date() );
            try {
                //模拟业务耗时. 跳过下次执行.
                Thread.sleep(20000);
                System.out.println(id+"BalanceJobImpl2:执行job done"+GsonUtils.toJson(shardingNum)  +" : "+ new Date() );
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            int i = ThreadLocalRandom.current().nextInt(10);
            if(i<8){
                System.out.println(id+"失败分区："+shardingNum.get(0));
                ArrayList<Integer> objects = new ArrayList<>();
                objects.add(shardingNum.get(0));
                return JobStatue.fail(objects);
            }
            return JobStatue.done();
        }

        @Override
        public JobStatue recoup(String id, List<Integer> shardingNum) {
            System.out.println(id+"开始补偿 ： "+ GsonUtils.toJson(shardingNum));
            return JobStatue.done();
        }

        @Override
        public void done(String id) {
            System.out.println(id+"BalanceJobImpl2:执行done over" + " : "+ new Date() );
        }

        @Override
        public void fail(String id, Map<Integer, String> failShardingNum) {
            System.out.println(id+"BalanceJobImpl2:执行 fail over" + " : "+ new Date() );
        }


    }
}

