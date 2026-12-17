package com.javaoffers.balance.job;

import java.util.concurrent.Future;

public class JobFuture {
    
    private volatile boolean done = false;

    public boolean isDone(){
        return this.done;
    }

    public void done(){
        this.done = true;
    }

    public JobFuture() {
        this.done = done;
    }
}
