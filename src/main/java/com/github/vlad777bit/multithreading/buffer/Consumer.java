package com.github.vlad777bit.multithreading.buffer;

import java.util.concurrent.atomic.AtomicLong;

public class Consumer extends Thread {
    private final BoundedBuffer<Integer> lockBuf;           // может быть null
    private final SyncBoundedBuffer<Integer> syncBuf;       // может быть null
    private final AtomicLong sumCollector;                  // собираем сумму как «обработку»

    public Consumer(BoundedBuffer<Integer> buf, AtomicLong sumCollector, String name) {
        super(name);
        this.lockBuf = buf;
        this.syncBuf = null;
        this.sumCollector = sumCollector;
    }

    public Consumer(SyncBoundedBuffer<Integer> buf, AtomicLong sumCollector, String name) {
        super(name);
        this.lockBuf = null;
        this.syncBuf = buf;
        this.sumCollector = sumCollector;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                Integer x = (lockBuf != null) ? lockBuf.take() : syncBuf.take();
                if (x == null) break; // буфер закрыт и пуст
                // имитация обработки
                sumCollector.addAndGet(x);
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
