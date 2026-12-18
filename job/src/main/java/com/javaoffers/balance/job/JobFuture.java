package com.javaoffers.balance.job;

import java.util.concurrent.Future;

public class JobFuture {
    
    private volatile boolean done = false;

    private Future future;

    public JobFuture() {}

    public boolean isDone(){
        return this.done;
    }

    public void done(){
        this.done = true;
    }

    public void setFuture(Future future){
        this.future = future;
    }

    public void cancel(){
        if(this.future != null && !this.future.isDone()){
            this.future.cancel(true);
        }
        this.done();
    }
}
