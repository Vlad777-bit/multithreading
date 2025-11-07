package com.github.vlad777bit.multithreading.blockingq;

import java.net.URI;
import java.util.List;
import java.util.concurrent.BlockingQueue;

public class UrlProducer implements Runnable {
    private final BlockingQueue<UrlTask> queue;
    private final List<URI> uris;

    public UrlProducer(BlockingQueue<UrlTask> queue, List<URI> uris) {
        this.queue = queue;
        this.uris = uris;
    }

    @Override
    public void run() {
        try {
            for (URI uri : uris) {
                queue.put(new UrlTask(uri)); // блокирующая постановка
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
