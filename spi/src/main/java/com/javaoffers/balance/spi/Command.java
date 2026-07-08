package com.javaoffers.balance.spi;

import com.javaoffers.balance.spi.role.Role;

/**
 * Broadcast commands.
 * It also indicates the current state of the participants
 */
public enum Command {
    /**
     * ignore Command. or mean that participant just start .
     */
    NODE(null),
    /**
     * Stop the participants from doing the work.
     * Whether work stops depends on the specific participants who achieve it
     */
    PENDING(Role.COORDINATOR),

    /**
     * When participants receive pending, it is sent to the coordinator pending_done.
     */
    PENDING_DONE(Role.PARTICIPANT),

    /**
     * sharding strategy.
     */
    SHARDING(Role.COORDINATOR),

    /**
     *  When participants receive SHARDING, it is sent to the coordinator SHARDING_DONE.
     */
    SHARDING_DONE(Role.PARTICIPANT),

    /**
     * Let participants start their assignments
     */
    RUNNING(Role.COORDINATOR),

    /**
     * When participants receive RUNNING, it is sent to the coordinator RUNNING_DONE.
     */
    RUNNING_DONE(Role.PARTICIPANT),

    /**
     * A round of broadcasting was completed.
     * pending->sharding->running->finish.
     */
    FINISH(Role.COORDINATOR),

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

    /**
     * Expected orders
     */
    private Command expectCommand;

    Command(Role role){
        this.role = role;
    }

    public Command expectCommand(){
        switch (this){
            case PENDING:
                return PENDING_DONE;
            case SHARDING:
                return SHARDING_DONE;
            case RUNNING:
                return RUNNING_DONE;
            default:
                throw  new UnsupportedOperationException();
        }
    }
}