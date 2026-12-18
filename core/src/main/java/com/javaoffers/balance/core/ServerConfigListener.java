package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.ServerListener;

public abstract class AbstractServerListener<T extends BalanceMetaInfo> implements ServerListener<T> {

    @Override
    public void create(T t, BalanceServer<?> balanceServer) {}

    @Override
    public void update(T t, BalanceServer<?> balanceServer) {
        notify(t);
    }

    @Override
    public void delete(T t, BalanceServer<?> balanceServer) {}

    public abstract void notify(T t);

    public abstract Class metaClass();
}
