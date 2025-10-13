package com.github.vlad777bit.multithreading.contention;

import java.util.concurrent.atomic.AtomicBoolean;

public final class LivelockDemo {
    private final AtomicBoolean leftWants = new AtomicBoolean(true);
    private final AtomicBoolean rightWants = new AtomicBoolean(true);

    public void run(long millis) throws InterruptedException {
        Thread left = new Thread(() -> loop("Left"), "Left");
        Thread right = new Thread(() -> loop("Right"), "Right");

        left.start(); right.start();
        Thread.sleep(millis);
        left.interrupt(); right.interrupt();
        left.join(); right.join();
    }

    private void loop(String name) {
        while (!Thread.currentThread().isInterrupted()) {
            // оба «уступают дорогу» друг другу — состояния меняются, прогресса нет
            if (name.equals("Left")) {
                leftWants.set(false);
                Thread.onSpinWait();
                leftWants.set(true);
            } else {
                rightWants.set(false);
                Thread.onSpinWait();
                rightWants.set(true);
            }
        }
    }
}
