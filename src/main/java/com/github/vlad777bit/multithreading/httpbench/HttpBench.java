package com.github.vlad777bit.multithreading.httpbench;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class HttpBench implements AutoCloseable {
    private final ThreadPoolExecutor executor;
    private final HttpClient client;

    public HttpBench(int core, int max, int queueCapacity, Duration keepAlive, Duration requestTimeout) {
        this.executor = new ThreadPoolExecutor(
                core, max,
                keepAlive.toMillis(), TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                namedFactory("httpbench-worker"),
                new ThreadPoolExecutor.CallerRunsPolicy() // если очередь полна — выполняет в вызывающем потоке
        );
        this.executor.allowCoreThreadTimeOut(true);

        this.client = HttpClient.newBuilder()
                .executor(executor) // <--- используем свой пул потоков
                .connectTimeout(requestTimeout)
                .version(HttpClient.Version.HTTP_2)
                .build();
    }

    public List<HttpBenchResult> run(Collection<URI> uris, Duration requestTimeout) {
        Objects.requireNonNull(uris);
        List<CompletableFuture<HttpBenchResult>> futures = new ArrayList<>(uris.size());

        for (URI uri : uris) {
            HttpRequest req = HttpRequest.newBuilder(uri)
                    .timeout(requestTimeout)
                    .GET()
                    .build();

            long t0 = System.nanoTime();
            CompletableFuture<HttpBenchResult> fut =
                    client.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                            .<HttpBenchResult>handle((resp, ex) -> {
                                long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
                                if (ex != null) {
                                    String msg = ex.getClass().getSimpleName() + ": " + ex.getMessage();
                                    return new HttpBenchResult(uri, -1, ms, msg);
                                } else {
                                    return new HttpBenchResult(uri, resp.statusCode(), ms, null);
                                }
                            });

            futures.add(fut);
        }

        // дождаться всех
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

        List<HttpBenchResult> results = new ArrayList<>(futures.size());
        for (CompletableFuture<HttpBenchResult> f : futures) {
            results.add(f.join());
        }
        return results;
    }

    public static ThreadFactory namedFactory(String base) {
        AtomicInteger seq = new AtomicInteger(1);
        return r -> {
            Thread t = new Thread(r, base + "-" + seq.getAndIncrement());
            t.setDaemon(false);
            return t;
        };
    }

    @Override public void close() {
        executor.shutdownNow();
    }
}
