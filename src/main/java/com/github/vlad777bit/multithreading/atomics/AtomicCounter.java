package com.github.vlad777bit.multithreading.atomics;

import java.util.concurrent.atomic.AtomicInteger;

/** Потокобезопасный счётчик на AtomicInteger. */
public class AtomicCounter {
    private final AtomicInteger ai = new AtomicInteger(0);

    public int increment() {
        return ai.incrementAndGet();
    }

    public int get() {
        return ai.get();
    }
}
