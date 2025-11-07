package com.github.vlad777bit.multithreading.vthreads;

import java.util.SplittableRandom;

final class TaskWork {
    private static final SplittableRandom RND = new SplittableRandom();

    /**
     * Имитация "неблокирующего I/O": небольшой сон (5–15 ms).
     * Для виртуальных потоков это дешёво: спящий vthread паркуется.
     */
    static void doIoLikeWork(int taskId, boolean verbose) {
        if (verbose) {
            System.out.printf("task=%d thread=%s%n", taskId, Thread.currentThread().getName());
        }
        try {
            Thread.sleep(RND.nextInt(5, 16)); // 5..15 ms
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
