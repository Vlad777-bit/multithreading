package com.github.vlad777bit.multithreading.executors;

import java.time.Duration;
import java.util.concurrent.*;

public final class LongTaskDemo {

    /**
     * Долгая задача (5–10 секунд), поддерживающая прерывание.
     */
    public static Callable<String> longInterruptibleTask(Duration total) {
        return () -> {
            long deadline = System.nanoTime() + total.toNanos();
            try {
                while (System.nanoTime() < deadline) {
                    // имитируем работу небольшими порциями, чтобы ловить interrupt
                    Thread.sleep(200);
                }
                return "DONE";
            } catch (InterruptedException e) {
                // корректное завершение по cancel(true)
                Thread.currentThread().interrupt();
                return "CANCELLED";
            }
        };
    }

    /**
     * Запускает задачу и пытается отменить через delayCancel (2–3 сек).
     */
    public static void runCancellationDemo() throws Exception {
        System.out.println("\n=== Future cancel() demo ===");
        ExecutorService pool = Executors.newSingleThreadExecutor(r -> new Thread(r, "cancel-demo"));
        try {
            Future<String> fut = pool.submit(longInterruptibleTask(Duration.ofSeconds(8)));
            // ждём 2.5 сек и отменяем
            Thread.sleep(2500);
            boolean cancelled = fut.cancel(true); // просим прервать поток
            System.out.println("cancel() requested: " + cancelled);
            // попытка получить результат бросит CancellationException, если отменено
            try {
                System.out.println("get(): " + fut.get());
            } catch (CancellationException ce) {
                System.out.println("get(): CancellationException (ок)");
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
