package com.github.vlad777bit.multithreading.states;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StateWatcher implements Runnable {
    private final Thread[] targets;
    private final long delayMs;
    private volatile boolean running = true;
    private final Map<Thread, Thread.State> last = new ConcurrentHashMap<>();

    public StateWatcher(Thread[] targets, long delayMs) {
        this.targets = Arrays.copyOf(targets, targets.length);
        this.delayMs = delayMs;
    }

    public void stopWatching() {
        this.running = false;
    }

    @Override
    public void run() {
        // Инициализация
        for (Thread t : targets) {
            last.put(t, t.getState());
        }
        while (running) {
            for (Thread t : targets) {
                Thread.State now = t.getState();
                Thread.State prev = last.get(t);
                if (prev != now) {
                    String ts = LocalTime.now().withNano(0).toString();
                    System.out.printf("[%s] %s%n", ts, States.fmt(t));
                    last.put(t, now);
                }
            }
            // если все TERMINATED — можно выйти
            boolean allTerminated = true;
            for (Thread t : targets) {
                if (t.getState() != Thread.State.TERMINATED) {
                    allTerminated = false; break;
                }
            }
            if (allTerminated) break;

            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
