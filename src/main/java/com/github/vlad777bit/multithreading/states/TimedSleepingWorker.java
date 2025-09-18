package com.github.vlad777bit.multithreading.states;

public class TimedSleepingWorker extends Thread {
    private final long sleepMs;
    private final int rounds;

    public TimedSleepingWorker(long sleepMs, int rounds) {
        super("TimedSleepingWorker");
        this.sleepMs = sleepMs;
        this.rounds = rounds;
    }

    @Override
    public void run() {
        for (int i = 1; i <= rounds; i++) {
            try {
                Thread.sleep(sleepMs); // -> TIMED_WAITING
            } catch (InterruptedException e) {
                currentThread().interrupt();
                return;
            }
            // краткая работа (RUNNABLE)
            double x = Math.sqrt(i) * Math.random();
            if (x < -1) System.out.print(""); // неважно, просто чтобы что-то посчитать
        }
    }
}
