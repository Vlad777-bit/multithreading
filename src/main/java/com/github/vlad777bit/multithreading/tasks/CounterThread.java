package com.github.vlad777bit.multithreading.tasks;

import com.github.vlad777bit.multithreading.service.CounterService;

public class CounterThread extends Thread {
    private final int limit;
    private final long pauseMs;
    private final CounterService service = new CounterService();

    public CounterThread(String name, int limit, long pauseMs) {
        super(name);
        this.limit = limit;
        this.pauseMs = pauseMs;
    }

    @Override
    public void run() {
        for (int i = 1; i <= limit; i++) {
            service.doStep(getName(), i);
            try {
                Thread.sleep(pauseMs);
            } catch (InterruptedException e) {
                currentThread().interrupt();
                return;
            }
        }
    }
}
