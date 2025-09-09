package com.github.vlad777bit.multithreading.tasks;

public record LoggerTask(int limit, long pauseMs) implements Runnable {

    @Override
    public void run() {
        String name = Thread.currentThread().getName();

        for (int i = 1; i <= limit; i++) {
            System.out.printf("[%s] log #%d%n", name, i);

            try {
                Thread.sleep(pauseMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
