package com.transit.engine;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class EventLog {


    static final int TENLEFT = 10;

    private final Queue<Event> pending = new ConcurrentLinkedQueue<>();
    private final Deque<Event> recent = new ArrayDeque<>();

    public void publish(Event event) {
        pending.offer(event);
    }

    public int drain(){
        int drained = 0;
        Event event;
        while ((event = pending.poll()) != null) {
            recent.addFirst(event);
            if (recent.size()  > TENLEFT){
                recent.removeLast();
            }
            drained++;
        }
        return drained;
    }


    //List immutable
    public List<Event> recent(){
        return List.copyOf(recent);
    }



}
