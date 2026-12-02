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
     * The coordinator's serial number is lower than the participant's。
     * Usually, after receiving this notification, the coordinator adds a 256. re-PENDING function.
     * Ultimately, the coordinator will be the largest in the entire cluster。
     */
    LOW_SEQ(Role.PARTICIPANT),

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
     * A round of broadcasting was completed.
     * pending->sharding->finish.
     */
    FINISH_SHARDING(Role.COORDINATOR),

    /**
     * Let participants start their assignments
     */
    RUNNING(Role.COORDINATOR),

    /**
     * When participants receive RUNNING, it is sent to the coordinator RUNNING_STARTED.
     */
    RUNNING_STARTED(Role.PARTICIPANT),

    /**
     * 完成广播命令：running
     */
    FINISH_RUNNING_STARTED(Role.COORDINATOR),

    /**
     * 调度已经完成， 并通知协调者。这样协调者才能进行下一次调度的判断。
     * 调度只能由协调者出发。因为调度前要做预处理。
     */
    RUNNING_WORK_DONE(Role.PARTICIPANT),

    /**
     * 失败整个调度流程. 分片在补偿的过程中也失败了.
     */
    FAIL_RUNNING_WORK_DONE(Role.PARTICIPANT),

    /**
     * 完成工作整个流程
     */
    FINISH_RUNNING_WORK_DONE(Role.COORDINATOR),

    /**
     * 参与者忽略协调者发送的命令。表示参与者还在工作未完成。暂时不能处理协调者的命令。
     * 比如： 协调者发送了pending。 但是参与者还在工作。暂时还不能处理pending
     */
    WORKING(Role.PARTICIPANT),

    /**
     * 跳过超市检查
     */
    SKIP_TIME_OUT_CHECK(Role.COORDINATOR),

    /**
     * 退出 / 挂了
     */
    EXITED(Role.PARTICIPANT),

    /**
     * 协调者告知参与者后续不要参加工作了.
     * 通常情况下，认为参与者状态不稳定.
     * @param COORDINATOR
     */
    NO_ACK_DOWN(Role.COORDINATOR)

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
                return RUNNING_STARTED;
            default:
                throw  new UnsupportedOperationException();
        }
    }
}
