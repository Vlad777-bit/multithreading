package com.github.vlad777bit.multithreading.vthreads;

import java.util.ArrayList;
import java.util.List;

/**
 * Запускает N задач в обычных (платформенных) потоках.
 */
public final class PlatformThreadsRunner {

    public static long runWithClassicThreads(int tasks, boolean verbose) throws InterruptedException {
        long t0 = System.nanoTime();

        List<Thread> threads = new ArrayList<>(tasks);
        for (int i = 1; i <= tasks; i++) {
            final int id = i;
            Thread t = new Thread(() -> TaskWork.doIoLikeWork(id, verbose && id <= 20),
                    "pt-" + id);
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) t.join();

        long dt = System.nanoTime() - t0;
        return dt;
    }
}
