package com.javaoffers.balance.sample;

import com.javaoffers.balance.core.BalanceParticipant;
import com.javaoffers.balance.core.BroadcastInfo;
import com.javaoffers.balance.spi.Command;

public class ZookeeperBalanceParticipant extends BalanceParticipant {

    public Command accept(BroadcastInfo broadcast) {

        return null;
    }

}
