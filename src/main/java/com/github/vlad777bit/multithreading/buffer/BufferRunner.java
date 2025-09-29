package com.github.vlad777bit.multithreading.buffer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Configuration
public class BufferRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "buffer")
    CommandLineRunner runBuffer() {
        return args -> {
            // параметры нагрузки
            int capacity = 1_000;
            int producersN = 4;
            int consumersN = 4;
            int itemsPerProducer = 250_000; // всего элементов = 1_000_000

            // 1) ReentrantLock + Condition
            System.out.println("\n=== ReentrantLock + Condition ===");
            long timeLock = runScenarioLock(capacity, producersN, consumersN, itemsPerProducer);

            // 2) synchronized + wait/notifyAll
            System.out.println("\n=== synchronized + wait/notifyAll ===");
            long timeSync = runScenarioSync(capacity, producersN, consumersN, itemsPerProducer);

            System.out.println("\n=== Summary (lower is better) ===");
            System.out.printf("Lock/Condition : %d ms%n", timeLock);
            System.out.printf("synchronized   : %d ms%n", timeSync);
        };
    }

    private long runScenarioLock(int capacity, int producersN, int consumersN, int itemsPerProducer) throws InterruptedException {
        BoundedBuffer<Integer> buf = new BoundedBuffer<>(capacity);
        var sum = new AtomicLong(0);

        Producer[] producers = new Producer[producersN];
        Consumer[] consumers = new Consumer[consumersN];

        for (int i = 0; i < producersN; i++) {
            producers[i] = new Producer(buf, itemsPerProducer, "P-L-" + (i+1));
        }
        for (int i = 0; i < consumersN; i++) {
            consumers[i] = new Consumer(buf, sum, "C-L-" + (i+1));
        }

        long t0 = System.nanoTime();
        for (Thread t : producers) t.start();
        for (Thread t : consumers) t.start();

        for (Thread t : producers) t.join();
        // закрываем буфер, чтобы потребители корректно завершились
        buf.close();
        for (Thread t : consumers) t.join();

        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        System.out.printf("Lock-run: sum=%d, time=%d ms%n", sum.get(), ms);
        return ms;
    }

    private long runScenarioSync(int capacity, int producersN, int consumersN, int itemsPerProducer) throws InterruptedException {
        SyncBoundedBuffer<Integer> buf = new SyncBoundedBuffer<>(capacity);
        var sum = new AtomicLong(0);

        Producer[] producers = new Producer[producersN];
        Consumer[] consumers = new Consumer[consumersN];

        for (int i = 0; i < producersN; i++) {
            producers[i] = new Producer(buf, itemsPerProducer, "P-S-" + (i+1));
        }
        for (int i = 0; i < consumersN; i++) {
            consumers[i] = new Consumer(buf, sum, "C-S-" + (i+1));
        }

        long t0 = System.nanoTime();
        for (Thread t : producers) t.start();
        for (Thread t : consumers) t.start();

        for (Thread t : producers) t.join();
        buf.close();
        for (Thread t : consumers) t.join();

        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        System.out.printf("Sync-run: sum=%d, time=%d ms%n", sum.get(), ms);
        return ms;
    }
}
