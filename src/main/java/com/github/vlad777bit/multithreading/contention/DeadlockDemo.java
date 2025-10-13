package com.github.vlad777bit.multithreading.contention;

public final class DeadlockDemo {
    private final Object resourceA = new Object();
    private final Object resourceB = new Object();

    public void run() throws InterruptedException {
        Thread t1 = new Thread(() -> {
            synchronized (resourceA) {
                sleep(100); // даём второму потоку шанс захватить B
                synchronized (resourceB) {
                    System.out.println("T1 acquired A then B");
                }
            }
        }, "T1-A-then-B");

        Thread t2 = new Thread(() -> {
            synchronized (resourceB) {
                sleep(100);
                synchronized (resourceA) {
                    System.out.println("T2 acquired B then A");
                }
            }
        }, "T2-B-then-A");

        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
