package com.github.vlad777bit.multithreading.collector;

import java.util.SplittableRandom;

public class Producer extends Thread {
    private final DataCollector dc;
    private final int items;
    private final String namePrefix;
    private final SplittableRandom rnd = new SplittableRandom();

    public Producer(DataCollector dc, int items, String name) {
        super(name);
        this.dc = dc;
        this.items = items;
        this.namePrefix = name;
        setDaemon(false);
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= items; i++) {
                // иногда делаем дубликаты ключей, чтобы проверить isAlreadyProcessed
                String key = (i % 20 == 0) ? (namePrefix + "-dup-" + (i/20)) : (namePrefix + "-" + i);
                int val = rnd.nextInt(1, 100);
                dc.collectItem(new Item(key, val));
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
