package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.BalanceServerConfiguration;
import com.javaoffers.balance.support.zk.ZookeeperBalanceServer;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;

import java.util.UUID;

/**
 * test ZookeeperBalanceServer
 */
public class ZookeeperBalanceServerSample {

    public static void main(String[] args) throws InterruptedException {
        for(int i=0; i<5; i++){
            CuratorFramework curatorFramework = getCuratorFramework();
            curatorFramework.start();
            String id = UUID.randomUUID().toString();
            ZookeeperBalanceServer zookeeperBalanceServer =
                    new ZookeeperBalanceServer(curatorFramework,
                            5, id, new ZookeeperBalanceCoordinator(),
                            new ZookeeperBalanceParticipant());
            zookeeperBalanceServer.start();
        }

        System.out.printf("========》");

        Thread.currentThread().join();
    }

    private static CuratorFramework getCuratorFramework() {
        ExponentialBackoffRetry retry = new ExponentialBackoffRetry(1000, 3);
        CuratorFramework client = CuratorFrameworkFactory.newClient("localhost:2181", retry);
        return client;
    }
}
