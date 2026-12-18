package com.javaoffers.balance.core.task;

import com.javaoffers.balance.core.AbstractBalanceServer;
import com.javaoffers.balance.core.ServerRestartListener;
import java.util.List;

/**
 * 服务每次重启的时候做一次通知.
 */
public class ServerRestartListenerTask extends BalanceTask{

    public ServerRestartListenerTask(AbstractBalanceServer balanceServer) {
        super(balanceServer);
    }

    @Override
    public void run() {
        List<ServerRestartListener> listeners = getBalanceServer().getRestartListenersOnlyRead();
        for(ServerRestartListener listener : listeners){
            try{
                listener.notify(getBalanceServer());
            }catch(Exception e){
                System.out.println("ServerRestartListener err " + e.getMessage());
            }
        }



    }

}
