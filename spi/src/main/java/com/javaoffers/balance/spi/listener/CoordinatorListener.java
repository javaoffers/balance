package com.javaoffers.balance.spi.listener;

import com.javaoffers.balance.spi.role.Coordinator;

/**
 * The coordinator listener.
 * Used to perceive the current state of the coordinator
 */
public interface CoordinatorListener<T> extends Listener<Coordinator<T>>{

}