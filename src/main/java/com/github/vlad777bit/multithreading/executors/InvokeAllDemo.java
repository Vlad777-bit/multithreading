package com.github.vlad777bit.multithreading.executors;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.*;

public final class InvokeAllDemo {

    public static void runInvokeAllDemo() throws Exception {
        System.out.println("\n=== invokeAll() demo ===");
        ExecutorService pool = Executors.newFixedThreadPool(4, r -> new Thread(r, "invokeAll-"));
        try {
            List<Callable<Integer>> tasks = new ArrayList<>();
            SplittableRandom rnd = new SplittableRandom();
            int n = 5; // 3–5 задач минимум
            for (int i = 0; i < n; i++) {
                final int id = i + 1;
                tasks.add(() -> {
                    int sleep = rnd.nextInt(1000, 3001); // 1–3 сек
                    Thread.sleep(sleep);
                    return sleep; // вернём "результат"
                });
            }

            List<Future<Integer>> futures = pool.invokeAll(tasks); // запускает одновременно
            for (int i = 0; i < futures.size(); i++) {
                int ms = futures.get(i).get();
                System.out.printf("Task #%d finished in %d ms%n", i + 1, ms);
            }
        } finally {
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
