package com.github.vlad777bit.multithreading.blockingq;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class UrlConsumer implements Runnable {
    private final BlockingQueue<UrlTask> queue;
    private final HttpClient client;
    private final AtomicLong okCount;
    private final AtomicLong failCount;

    public UrlConsumer(BlockingQueue<UrlTask> queue, AtomicLong okCount, AtomicLong failCount) {
        this.queue = queue;
        this.okCount = okCount;
        this.failCount = failCount;
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public void run() {
        try {
            while (true) {
                UrlTask task = queue.take(); // ждём задачу
                if (task.isPoison()) {
                    // возвращаем poison, чтобы другие потребители тоже завершились
                    queue.put(task);
                    break;
                }
                handle(task.uri());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void handle(URI uri) {
        long t0 = System.nanoTime();
        try {
            HttpRequest req = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(7))
                    .GET().build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            String title = TitleExtractor.extract(resp.body());
            long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
            System.out.printf("[OK ] %s | %d | %d ms | %s%n", uri, resp.statusCode(), ms, title);
            okCount.incrementAndGet();
        } catch (Exception ex) {
            long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
            System.out.printf("[ERR] %s | %s | %d ms%n", uri, ex.getClass().getSimpleName(), ms);
            failCount.incrementAndGet();
        }
    }
}
