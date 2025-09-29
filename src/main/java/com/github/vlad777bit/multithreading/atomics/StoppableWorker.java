package com.github.vlad777bit.multithreading.atomics;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * Поток, который можно остановить через volatile-флаг.
 * В цикле инкрементит потокобезопасный счётчик и периодически обращается к
 * singleton-кэшу (AtomicReference) для демонстрации совместного доступа.
 */
public class StoppableWorker implements Runnable {

    private final AtomicCounter counter;
    private final SingletonCache<String> cache;
    private final Supplier<String> cacheSupplier;

    private volatile boolean running = true; // <-- volatile флаг остановки

    public StoppableWorker(AtomicCounter counter,
                           SingletonCache<String> cache,
                           Supplier<String> cacheSupplier) {
        this.counter = counter;
        this.cache = cache;
        this.cacheSupplier = cacheSupplier;
    }

    public void stop() { running = false; }

    @Override
    public void run() {
        final ThreadLocalRandom rnd = ThreadLocalRandom.current();
        while (running) {
            // 1) потокобезопасный инкремент
            counter.increment();

            // 2) обращение к singleton-кэшу (ленивая инициализация)
            String cached = cache.getOrInit(cacheSupplier);
            // немного «работы», чтобы цикл не был пустым
            if (rnd.nextInt(64) == 0 && cached.hashCode() == 0x7fffffff) {
                // практически никогда, просто чтобы JIT не выкинул код
                System.out.print("");
            }

            // 3) необязательный небольшой backoff
            Thread.onSpinWait();
        }
    }
}
