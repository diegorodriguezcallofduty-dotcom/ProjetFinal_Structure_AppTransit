package com.transit.engine;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EventLogTest {

    private static final int THREADS = 8;
    private static final int EVENTS_PER_THREAD = 10_000;

    @Test
    void events_IsNotLostWithConcurrentLinkedQueue_IsAccepted() throws InterruptedException {
        EventLog log = new EventLog();
        List<Thread> producers = new ArrayList<>();
        for (int t = 0; t < THREADS; t++) {
            producers.add(new Thread(() -> {
                for (int i = 0; i < EVENTS_PER_THREAD; i++) {
                    log.publish(new Event(i, "test"));
                }
            }));
        }

        producers.forEach(Thread::start);
        for (Thread producer : producers) {
            producer.join();
        }

        assertEquals(THREADS * EVENTS_PER_THREAD, log.drain());
        assertEquals(EventLog.TENLEFT, log.recent().size());
    }


}
