package com.github.vlad777bit.multithreading.blockingq;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class BlockingQueueServer implements AutoCloseable {

    private final BlockingQueue<UrlTask> queue;
    private final ExecutorService producers;
    private final ExecutorService consumers;
    private final AtomicLong okCount = new AtomicLong();
    private final AtomicLong failCount = new AtomicLong();
    private final int consumerCount;

    public BlockingQueueServer(int consumerCount, int producerCount, int queueCapacity) {
        this.consumerCount = consumerCount;
        this.queue = new LinkedBlockingQueue<>(queueCapacity);

        this.producers = Executors.newFixedThreadPool(producerCount, named("producer-"));
        this.consumers = Executors.newFixedThreadPool(consumerCount, named("consumer-"));
    }

    public void start(List<URI> allUris) throws InterruptedException {
        // разбиваем входные URL между продюсерами поровну
        int producersN = ((ThreadPoolExecutor) producers).getCorePoolSize();
        List<List<URI>> shards = shard(allUris, producersN);

        // стартуем потребителей
        for (int i = 0; i < consumerCount; i++) {
            consumers.submit(new UrlConsumer(queue, okCount, failCount));
        }

        // стартуем производителей
        List<Future<?>> pf = new ArrayList<>();
        for (List<URI> shard : shards) {
            pf.add(producers.submit(new UrlProducer(queue, shard)));
        }

        // ждём завершения производителей
        for (Future<?> f : pf) {
            try { f.get(); } catch (ExecutionException ignored) {}
        }

        // кладём poison-pill для каждого потребителя
        for (int i = 0; i < consumerCount; i++) queue.put(UrlTask.POISON);

        // ждём завершения потребителей
        consumers.shutdown();
        consumers.awaitTermination(2, TimeUnit.MINUTES);
    }

    public long ok()   { return okCount.get(); }
    public long fail() { return failCount.get(); }

    @Override public void close() {
        producers.shutdownNow();
        consumers.shutdownNow();
    }

    private static ThreadFactory named(String pfx) {
        var seq = new java.util.concurrent.atomic.AtomicInteger(1);
        return r -> {
            Thread t = new Thread(r, pfx + seq.getAndIncrement());
            t.setDaemon(false);
            return t;
        };
    }

    private static List<List<URI>> shard(List<URI> list, int shards) {
        List<List<URI>> out = new ArrayList<>(shards);
        for (int i = 0; i < shards; i++) out.add(new ArrayList<>());
        for (int i = 0; i < list.size(); i++) out.get(i % shards).add(list.get(i));
        return out;
    }
}
