package com.github.vlad777bit.multithreading.executors;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Периодически: берёт ids -> асинхронно "запрашивает" данные -> обрабатывает успехи.
 */
public final class PeriodicDataAggregator implements AutoCloseable {
    private final ScheduledExecutorService scheduler;
    private final ExecutorService ioPool;
    private final Duration period;
    private final List<String> ids;

    public PeriodicDataAggregator(Duration period, int workers, List<String> ids) {
        this.period = period;
        this.ids = new ArrayList<>(ids);
        this.scheduler = Executors.newScheduledThreadPool(1, r -> new Thread(r, "aggregator-scheduler"));
        this.ioPool = new ThreadPoolExecutor(
                Math.max(1, workers/2), workers,
                30, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(ids.size()),
                r -> new Thread(r, "aggregator-io"),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * Запускает периодический сбор; runCount — сколько раз выполнить (для демо).
     */
    public void start(int runCount) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(runCount);
        scheduler.scheduleAtFixedRate(() -> {
            try {
                runOnce();
            } catch (Exception e) {
                System.out.println("aggregate error: " + e);
            } finally {
                latch.countDown();
            }
        }, 0, period.toMillis(), TimeUnit.MILLISECONDS);
        latch.await(); // подождём заданное количество запусков
    }

    /** Один цикл агрегирования. */
    public void runOnce() {
        System.out.println("\n" + LocalTime.now().withNano(0) + " | Aggregation tick");
        // имитация получения ID (в реале — из БД/сервиса)
        List<String> toProcess = List.copyOf(ids);

        List<CompletableFuture<Result>> futures = toProcess.stream()
                .map(id -> CompletableFuture.supplyAsync(() -> fetch(id), ioPool)
                        .handle((val, ex) -> {
                            if (ex != null) return Result.fail(id, ex.getClass().getSimpleName());
                            return Result.ok(id, val);
                        }))
                .collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

        long ok = 0, fail = 0;
        for (CompletableFuture<Result> f : futures) {
            Result r = f.join();
            if (r.ok) {
                ok++;
                // обработка успешного результата (лог/сохранение)
                System.out.printf("OK   | id=%s data=%s%n", r.id, r.data);
            } else {
                fail++;
                System.out.printf("FAIL | id=%s reason=%s%n", r.id, r.error);
            }
        }
        System.out.printf("Summary: ok=%d fail=%d%n", ok, fail);
    }

    /** Имитация внешнего вызова: 100–400 мс, 20% — ошибка. */
    private static String fetch(String id) {
        SplittableRandom rnd = new SplittableRandom();
        try {
            Thread.sleep(rnd.nextInt(100, 401));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (rnd.nextInt(100) < 20) throw new RuntimeException("IO timeout");
        return "value-for-" + id;
    }

    private record Result(String id, boolean ok, String data, String error) {
        static Result ok(String id, String data)    { return new Result(id, true,  data,  null); }
        static Result fail(String id, String error) { return new Result(id, false, null,  error); }
    }

    @Override public void close() {
        scheduler.shutdownNow();
        ioPool.shutdownNow();
    }
}
