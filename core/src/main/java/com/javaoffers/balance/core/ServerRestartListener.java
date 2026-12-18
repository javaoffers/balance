package com.javaoffers.balance.core;

import com.javaoffers.balance.spi.BalanceServer;
import com.javaoffers.balance.spi.listener.ServerListener;
/**
 * 服务重启监听器.
 */
public interface ServerRestartListener  {

    public void notify(AbstractBalanceServer balanceServer);

}
