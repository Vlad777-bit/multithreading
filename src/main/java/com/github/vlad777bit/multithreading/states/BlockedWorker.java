package com.github.vlad777bit.multithreading.states;

public class BlockedWorker extends Thread {
    private final Object lock;

    public BlockedWorker(Object lock) {
        super("BlockedWorker");
        this.lock = lock;
    }

    @Override
    public void run() {
        synchronized (lock) {
            // сюда попадём после того, как LockHolder отпустит монитор
            System.out.println(getName() + ": acquired lock, work...");
            try {
                Thread.sleep(300); // чуть поработаем
            } catch (InterruptedException e) {
                currentThread().interrupt();
            }
        }
    }
}
