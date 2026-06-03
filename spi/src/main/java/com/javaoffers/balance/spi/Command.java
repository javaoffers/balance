package com.javaoffers.balance.spi;

/**
 * Broadcast commands
 */
public enum Command {
    /**
     * ignore Command.
     */
    NODE,
    /**
     * Stop the participants from doing the work.
     */
    PENDING,
    /**
     * Let participants start their assignments
     */
    RUNNING,
    /**
     * Participants provide feedback to the coordinator. This indicates the command has been completed
     */
    FINISH,

    /**
     * The coordinator's serial number is lower than the participant's。
     * Usually, after receiving this notification, the coordinator adds a 256. re-PENDING function.
     * Ultimately, the coordinator will be the largest in the entire cluster。
     */
    LOW_SEQ,
}