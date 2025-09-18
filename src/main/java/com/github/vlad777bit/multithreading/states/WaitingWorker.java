package com.github.vlad777bit.multithreading.states;

public class WaitingWorker extends Thread {
    private final Object lock;

    public WaitingWorker(Object lock) {
        super("WaitingWorker");
        this.lock = lock;
    }

    @Override
    public void run() {
        synchronized (lock) {
            try {
                System.out.println(getName() + ": going to wait()");
                lock.wait(); // -> WAITING (пока Notifier не вызовет notify)
                System.out.println(getName() + ": notified, continuing...");
            } catch (InterruptedException e) {
                currentThread().interrupt();
            }
        }
    }
}
