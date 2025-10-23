package com.github.vlad777bit.multithreading.events;

import java.util.concurrent.atomic.AtomicLong;

public final class EventSubscribers {
    public static Subscriber loggingSubscriber(String name, AtomicLong counter) {
        return e -> {
            // имитация обработки
            counter.incrementAndGet();
            // Можно логировать каждое N-е событие:
            // if (counter.get() % 1000 == 0) System.out.printf("[%s] %s%n", name, e);
        };
    }

    public static Subscriber slowSubscriber(String name, long delayMs, AtomicLong counter) {
        return e -> {
            try { Thread.sleep(delayMs); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            counter.incrementAndGet();
        };
    }
}
