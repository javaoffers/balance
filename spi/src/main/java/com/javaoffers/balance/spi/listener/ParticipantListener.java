package com.javaoffers.balance.spi.listener;

import com.javaoffers.balance.spi.role.Participant;

/**
 * Participants are monitored.
 * Used to perceive participants' states
 */
public interface ParticipantListener<T> extends Listener<Participant<T>>{

}