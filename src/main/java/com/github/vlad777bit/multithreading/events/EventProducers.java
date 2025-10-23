package com.github.vlad777bit.multithreading.events;

import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class EventProducers implements AutoCloseable {
    private final ExecutorService producers;
    private final SplittableRandom rnd = new SplittableRandom();

    public EventProducers(int n) {
        this.producers = Executors.newFixedThreadPool(n, r -> new Thread(r, "producer-"));
    }

    public void start(EventBus bus, String topic, int messagesPerProducer) {
        for (int i = 0; i < ((java.util.concurrent.ThreadPoolExecutor) producers).getCorePoolSize(); i++) {
            final int id = i + 1;
            producers.submit(() -> {
                for (int m = 1; m <= messagesPerProducer; m++) {
                    String payload = "msg#" + m + " from P" + id;
                    boolean ok = bus.publish(Event.of(topic, payload));
                    if (!ok) {
                        // можно логировать дропы продюсера
                    }
                    try { Thread.sleep(rnd.nextInt(1, 5)); } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); return;
                    }
                }
            });
        }
    }

    @Override public void close() {
        producers.shutdownNow();
    }
}
