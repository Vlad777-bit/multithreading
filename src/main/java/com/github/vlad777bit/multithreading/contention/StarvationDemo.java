package com.github.vlad777bit.multithreading.contention;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public final class StarvationDemo {
    private final ReentrantLock unfairLock = new ReentrantLock(false); // нечестный
    private volatile boolean running = true;

    public void run(long millis) throws InterruptedException {
        Thread hog = new Thread(this::hogLoop, "Hog-HighPriority");
        hog.setPriority(Thread.NORM_PRIORITY + 2); // может усилить эффект

        Thread starved = new Thread(this::starvedLoop, "Starved-LowPriority");
        starved.setPriority(Thread.NORM_PRIORITY - 2);

        hog.start(); starved.start();

        Thread.sleep(millis);
        running = false;
        hog.join(); starved.join();
    }

    private void hogLoop() {
        while (running) {
            if (unfairLock.tryLock()) {
                try { busy(2000); } finally { unfairLock.unlock(); }
            }
            // «мало» отдаём квантов
        }
    }

    private void starvedLoop() {
        long acquired = 0;
        while (running) {
            try {
                if (unfairLock.tryLock(1, TimeUnit.MILLISECONDS)) {
                    try { acquired++; } finally { unfairLock.unlock(); }
                }
            } catch (InterruptedException ignored) {}
            // поток часто проигрывает гонку за lock и почти не выполняется
        }
        System.out.println("Starved acquired lock times: " + acquired);
    }

    private static void busy(int iterations) {
        double x = 0;
        for (int i = 0; i < iterations; i++) x += Math.sqrt(i);
    }
}
