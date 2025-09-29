package com.github.vlad777bit.multithreading.buffer;

import java.util.SplittableRandom;

public class Producer extends Thread {
    private final BoundedBuffer<Integer> lockBuf; // может быть null
    private final SyncBoundedBuffer<Integer> syncBuf; // может быть null
    private final int items;
    private final SplittableRandom rnd = new SplittableRandom();

    /** Для ReentrantLock-буфера */
    public Producer(BoundedBuffer<Integer> buf, int items, String name) {
        super(name);
        this.lockBuf = buf;
        this.syncBuf = null;
        this.items = items;
    }

    /** Для synchronized-буфера */
    public Producer(SyncBoundedBuffer<Integer> buf, int items, String name) {
        super(name);
        this.lockBuf = null;
        this.syncBuf = buf;
        this.items = items;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= items; i++) {
                int value = rnd.nextInt(1, 100);
                if (lockBuf != null) lockBuf.put(value);
                else syncBuf.put(value);

                // имитация работы
                // Thread.onSpinWait(); // no-op, можно оставить пусто
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
