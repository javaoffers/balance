package com.javaoffers.balance.spi.role;

public enum Role {
    /**
     * 服务第一次启动的时候. 无任何角色
     */
    NODE,

    /**
     * 协调者.
     */
    COORDINATOR,

    /**
     * 参与者.
     */
    PARTICIPANT,
}