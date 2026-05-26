package com.javaoffers.balance.spi;

/**
 * Broadcast information.
 */
public interface Broadcast<T> {

    /**
     * command.
     * @return
     */
    Command getCommand();

    /**
     * information
     * @return
     */
    T getData();
}