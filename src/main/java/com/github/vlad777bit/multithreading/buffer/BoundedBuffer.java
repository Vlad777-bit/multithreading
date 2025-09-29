package com.github.vlad777bit.multithreading.buffer;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Потокобезопасный кольцевой буфер фиксированного размера.
 * Синхронизация через ReentrantLock и две Condition: notEmpty / notFull.
 */
public class BoundedBuffer<T> {
    private final Object[] items;
    private int putIndex = 0;
    private int takeIndex = 0;
    private int count = 0;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull  = lock.newCondition();

    private volatile boolean closed = false;

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.items = new Object[capacity];
    }

    /** Добавить элемент; если буфер полон — ждать. */
    public void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (!closed && count == items.length) {
                notFull.await();          // ждём освобождения места
            }
            if (closed) return;           // игнорируем put после закрытия (или можно бросить исключение)
            items[putIndex] = item;
            putIndex = (putIndex + 1) % items.length;
            count++;
            notEmpty.signal();            // разбудим одного ожидающего потребителя
        } finally {
            lock.unlock();
        }
    }

    /**
     * Извлечь элемент; если пуст — ждать. Возвращает null, если буфер закрыт и пуст.
     */
    @SuppressWarnings("unchecked")
    public T take() throws InterruptedException {
        lock.lock();
        try {
            while (count == 0) {
                if (closed) return null;  // закрыт и пуст — больше элементов не будет
                notEmpty.await();         // ждём появления данных
            }
            Object x = items[takeIndex];
            items[takeIndex] = null;
            takeIndex = (takeIndex + 1) % items.length;
            count--;
            notFull.signal();             // разбудим одного ожидающего производителя
            return (T) x;
        } finally {
            lock.unlock();
        }
    }

    /** Закрыть буфер: разбудить всех ожидающих, чтобы они корректно завершились. */
    public void close() {
        lock.lock();
        try {
            closed = true;
            notEmpty.signalAll();
            notFull.signalAll();
        } finally {
            lock.unlock();
        }
    }
}
