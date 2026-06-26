package com.javaoffers.balance.spi;

import com.javaoffers.balance.spi.role.Role;

/**
 * Broadcast commands.
 * It also indicates the current state of the participants
 */
public enum Command {
    /**
     * ignore Command.
     */
    NODE(null),
    /**
     * Stop the participants from doing the work.
     */
    PENDING(Role.COORDINATOR),

    /**
     * sharding strategy.
     */
    SHARDING(Role.COORDINATOR),

    /**
     * Let participants start their assignments
     */
    RUNNING(Role.COORDINATOR),

    /**
     * Participants provide feedback to the coordinator. This indicates the command has been completed
     */
    FINISH(Role.PARTICIPANT),

    /**
     * The coordinator's serial number is lower than the participant's。
     * Usually, after receiving this notification, the coordinator adds a 256. re-PENDING function.
     * Ultimately, the coordinator will be the largest in the entire cluster。
     */
    LOW_SEQ(Role.PARTICIPANT),

    ;
    /**
     * who send the common.
     */
    private Role role;

    Command(Role role){
        this.role = role;
    }
}