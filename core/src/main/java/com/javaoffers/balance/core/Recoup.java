package com.javaoffers.balance.core;

public enum Recoup {
    /**
     * 不补偿
     */
    NONE,

    /**
     * 主动补偿。参与者进程正常，参与者主动通知协调者要补偿分片的信息
     */
    PROACTIVE,

    /**
     * 被动补偿。参与者进程退出，协调者被动感知下线的参与者分片信息进行补偿
     */
    PASSIVE,

    /**
     * 主动+被动
     */
    ALL,


}
