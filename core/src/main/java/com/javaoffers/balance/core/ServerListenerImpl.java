package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.ServerListener;

class ServerListenerImpl implements ServerListener <BalanceMetaInfo> {

    @Override
    public void create(BalanceMetaInfo t, BalanceServer<?> balanceServer) {
        //ignore
    }

    @Override
    public void update(BalanceMetaInfo t, BalanceServer<?> balanceServer) {
        AbstractBalanceServer abstractBalanceServer = (AbstractBalanceServer) balanceServer;
        BalanceServerConfiguration configuration = abstractBalanceServer.getBalanceServerConfiguration();
    }

    @Override
    public void delete(BalanceMetaInfo t, BalanceServer<?> balanceServer) {
        //ignore
    }

}
