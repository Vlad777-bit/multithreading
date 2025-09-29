package com.github.vlad777bit.multithreading.atomics;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier; // <-- добавили импорт

@Configuration
public class AtomicsRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "atomics")
    CommandLineRunner runAtomicsDemo() {
        return args -> {
            int threads = Math.max(2, Runtime.getRuntime().availableProcessors());
            Duration duration = Duration.ofSeconds(5);

            AtomicCounter counter = new AtomicCounter();
            SingletonCache<String> cache = new SingletonCache<>();

            // ЯВНЫЙ тип вместо var:
            Supplier<String> supplier = () -> "EXPENSIVE-CACHE-VALUE-" + System.currentTimeMillis();

            List<StoppableWorker> tasks = new ArrayList<>(threads);
            List<Thread> runners = new ArrayList<>(threads);
            for (int i = 0; i < threads; i++) {
                var worker = new StoppableWorker(counter, cache, supplier);
                tasks.add(worker);
                Thread t = new Thread(worker, "AtomicsWorker-" + (i + 1));
                t.start();
                runners.add(t);
            }

            long t0 = System.nanoTime();
            TimeUnit.MILLISECONDS.sleep(duration.toMillis());

            tasks.forEach(StoppableWorker::stop);
            for (Thread t : runners) t.join();

            long nanos = System.nanoTime() - t0;
            double seconds = nanos / 1_000_000_000.0;
            int total = counter.get();

            System.out.println("\n=== Atomics demo summary ===");
            System.out.printf("Threads           : %d%n", threads);
            System.out.printf("Duration          : %.2f s%n", seconds);
            System.out.printf("Total increments  : %,d%n", total);
            System.out.printf("Throughput        : ~%,.0f ops/s%n", total / seconds);
            System.out.printf("Cache value set   : %s%n", String.valueOf(cache.get()));

            System.out.println("\nNotes:");
            System.out.println("- volatile-флаг гарантирует видимость stop().");
            System.out.println("- AtomicInteger — атомарный инкремент без блокировок.");
            System.out.println("- AtomicReference — ленивая инициализация через CAS.");
        };
    }
}
