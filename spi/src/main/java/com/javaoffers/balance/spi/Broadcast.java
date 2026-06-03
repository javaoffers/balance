package com.javaoffers.balance.spi;

/**
 * Broadcast information.
 */
public interface Broadcast<T> {

    /**
     *
     * The serial number of this broadcast. This only increases in number.
     */
    int getSeq();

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