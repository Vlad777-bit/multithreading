package com.github.vlad777bit.multithreading.executors;

import java.time.LocalTime;
import java.util.concurrent.*;

public final class ScheduledTasksDemo {

    public static void runScheduledDemo() throws InterruptedException {
        System.out.println("\n=== ScheduledExecutorService demo ===");
        ScheduledExecutorService ses = Executors.newScheduledThreadPool(1, r -> new Thread(r, "scheduler"));
        try {
            Runnable periodic = () ->
                    System.out.println(LocalTime.now().withNano(0) + " | background: checking system status...");

            // каждые 1 секунду, старт через 0
            ScheduledFuture<?> handle = ses.scheduleAtFixedRate(periodic, 0, 1, TimeUnit.SECONDS);

            // подержим ~4 секунды
            Thread.sleep(4100);
            handle.cancel(false); // остановим периодическую
        } finally {
            ses.shutdown();
            ses.awaitTermination(3, TimeUnit.SECONDS);
        }
    }
}
