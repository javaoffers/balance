package com.javaoffers.balance.sample;

import com.javaoffers.balance.job.JobManager;
import com.javaoffers.balance.support.zk.ZookeeperBalanceCoordinator;
import com.javaoffers.balance.support.zk.ZookeeperBalanceParticipant;
import com.javaoffers.balance.support.zk.ZookeeperBalanceServer;
import org.apache.curator.framework.CuratorFramework;

import java.util.UUID;

/**
 * desc.
 *
 * @author cao ming jie create by 2026/8/26
 */
public class ZookeeperBalanceJobSample {
    public static void main(String[] args) {
        for(int i=0;i<5;i++){
            CuratorFramework curatorFramework = ZookeeperBalanceServerSample.getCuratorFramework();
            String id = UUID.randomUUID().toString();
            ZookeeperBalanceServer zookeeperBalanceServer =
                    new ZookeeperBalanceServer("ZookeeperBalanceJobSample", curatorFramework,
                            20, id, new ZookeeperBalanceCoordinator(),
                            new ZookeeperBalanceParticipant());

            JobManager jobManager = new JobManager(zookeeperBalanceServer, new PrintJobSample());
            jobManager.fire();
        }
    }
}
