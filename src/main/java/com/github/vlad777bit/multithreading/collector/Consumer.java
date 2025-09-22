package com.github.vlad777bit.multithreading.collector;

public class Consumer extends Thread {
    private final DataCollector dc;

    public Consumer(DataCollector dc, String name) {
        super(name);
        this.dc = dc;
        setDaemon(false);
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                Item item = dc.takeItem();
                // проверяем, не обрабатывали ли уже этот ключ
                if (!dc.isAlreadyProcessed(item.key())) {
                    // "обработка" (имитация)
                    // ... какую-то работу ...
                    dc.markProcessed(item.key(), item.value());
                } else {
                    // дубликат — можно просто игнорировать или вести дополнительную статистику
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
