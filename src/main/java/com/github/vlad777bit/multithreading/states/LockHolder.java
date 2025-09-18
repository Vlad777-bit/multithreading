package com.github.vlad777bit.multithreading.states;

public class LockHolder extends Thread {
    private final Object lock;
    private final long holdMs;

    public LockHolder(Object lock, long holdMs) {
        super("LockHolder");
        this.lock = lock;
        this.holdMs = holdMs;
        setDaemon(true); // вспомогательный поток
    }

    @Override
    public void run() {
        synchronized (lock) {
            try {
                Thread.sleep(holdMs);
            } catch (InterruptedException e) {
                currentThread().interrupt();
            }
        }
    }
}
