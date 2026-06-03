package com.javaoffers.balance.spi.listener;

import com.javaoffers.balance.spi.role.Participant;

public interface Listener<T> {
    void create(T t);
    void update(T t);
    void delete(T t);
}