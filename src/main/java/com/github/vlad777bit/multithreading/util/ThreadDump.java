package com.github.vlad777bit.multithreading.util;

import java.util.Comparator;
import java.util.Set;

public final class ThreadDump {
    private ThreadDump() {}

    public static void printActiveThreads() {
        Set<Thread> threads = Thread.getAllStackTraces().keySet();
        threads.stream()
                .filter(Thread::isAlive)
                .sorted(Comparator.comparing(Thread::getName))
                .forEach(t -> System.out.printf("name=%-30s id=%-5d state=%-12s daemon=%s%n",
                        t.getName(), t.getId(), t.getState(), t.isDaemon()));
    }
}
