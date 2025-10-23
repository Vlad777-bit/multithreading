package com.github.vlad777bit.multithreading.events;

@FunctionalInterface
public interface Subscriber {
    void onEvent(Event e) throws Exception;
}
