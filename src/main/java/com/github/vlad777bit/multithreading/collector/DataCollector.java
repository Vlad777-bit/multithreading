package com.github.vlad777bit.multithreading.collector;

import java.util.*;

public class DataCollector {
    private final Object lock = new Object();

    // буфер «производитель -> потребитель»
    private final Deque<Item> buffer = new ArrayDeque<>();
    private final int capacity;

    // уникальные ключи уже обработанных элементов
    private final Set<String> processedKeys = new HashSet<>();

    // статистика
    private long processedCount = 0;
    private long sumValues = 0;

    public DataCollector(int capacity) {
        this.capacity = capacity;
    }

    /** Добавляет элемент в общий буфер; ждёт, если буфер переполнен. */
    public void collectItem(Item item) throws InterruptedException {
        synchronized (lock) {
            while (buffer.size() >= capacity) {
                lock.wait(); // ждать, пока потребители освободят место
            }
            buffer.addLast(item);
            lock.notifyAll(); // есть новые данные
        }
    }

    /** Забирает элемент для обработки; ждёт, если буфер пуст. */
    public Item takeItem() throws InterruptedException {
        synchronized (lock) {
            while (buffer.isEmpty()) {
                lock.wait(); // ждать появления данных
            }
            Item it = buffer.removeFirst();
            lock.notifyAll(); // освободили место для производителей
            return it;
        }
    }

    /** Проверка: обрабатывали ли уже ключ (чтобы не дублировать работу). */
    public boolean isAlreadyProcessed(String key) {
        synchronized (lock) {
            return processedKeys.contains(key);
        }
    }

    /** Отметить обработку ключа и обновить статистику атомарно. */
    public void markProcessed(String key, int delta) {
        synchronized (lock) {
            if (processedKeys.add(key)) {
                processedCount++;
                sumValues += delta;
            }
        }
    }

    /** Альтернативный метод из задания — отдельное увеличение счётчика. */
    public void incrementProcessed() {
        synchronized (lock) {
            processedCount++;
        }
    }

    public long getProcessedCount() {
        synchronized (lock) {
            return processedCount;
        }
    }

    public long getSumValues() {
        synchronized (lock) {
            return sumValues;
        }
    }
}
