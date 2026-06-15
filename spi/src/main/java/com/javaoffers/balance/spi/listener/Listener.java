package com.javaoffers.balance.spi.listener;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.role.Participant;

/**
 * 监听器.
 * @param <T>
 */
public interface Listener<T> {
    void create(T t, BalanceServer<?> balanceServer);
    void update(T t, BalanceServer<?> balanceServer);
    void delete(T t, BalanceServer<?> balanceServer);
}