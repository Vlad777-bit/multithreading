package com.github.vlad777bit.multithreading.states;

public class Notifier extends Thread {
    private final Object lock;
    private final long delayMs;

    public Notifier(Object lock, long delayMs) {
        super("Notifier");
        this.lock = lock;
        this.delayMs = delayMs;
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            currentThread().interrupt();
        }
        synchronized (lock) {
            lock.notify();
        }
    }
}
