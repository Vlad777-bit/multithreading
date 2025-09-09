package com.github.vlad777bit.multithreading.service;

public class CounterService {
    public void doStep(String threadName, int i) {
        System.out.printf("[%s] step #%d%n", threadName, i);
    }
}
