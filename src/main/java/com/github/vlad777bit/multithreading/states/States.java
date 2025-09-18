package com.github.vlad777bit.multithreading.states;

public final class States {
    private States() {}

    public static void printState(Thread t) {
        System.out.printf("%-22s -> %-14s (id=%d, daemon=%s)%n",
                t.getName(), t.getState(), t.getId(), t.isDaemon());
    }

    public static String fmt(Thread t) {
        return String.format("%s -> %s", t.getName(), t.getState());
    }
}
