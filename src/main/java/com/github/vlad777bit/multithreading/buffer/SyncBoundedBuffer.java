package com.github.vlad777bit.multithreading.buffer;

public class SyncBoundedBuffer<T> {
    private final Object[] items;
    private int putIndex = 0;
    private int takeIndex = 0;
    private int count = 0;
    private boolean closed = false;

    public SyncBoundedBuffer(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.items = new Object[capacity];
    }

    public synchronized void put(T item) throws InterruptedException {
        while (!closed && count == items.length) {
            wait();
        }
        if (closed) return;
        items[putIndex] = item;
        putIndex = (putIndex + 1) % items.length;
        count++;
        notifyAll();
    }

    @SuppressWarnings("unchecked")
    public synchronized T take() throws InterruptedException {
        while (count == 0) {
            if (closed) return null;
            wait();
        }
        Object x = items[takeIndex];
        items[takeIndex] = null;
        takeIndex = (takeIndex + 1) % items.length;
        count--;
        notifyAll();
        return (T) x;
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}
