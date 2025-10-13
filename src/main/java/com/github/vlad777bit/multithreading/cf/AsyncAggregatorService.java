package com.github.vlad777bit.multithreading.cf;

import com.github.vlad777bit.multithreading.cf.model.FinalResult;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.*;
import java.util.function.Supplier;

@Service
public class AsyncAggregatorService implements AutoCloseable {

    // Именованный демон-пул (НЕ commonPool)
    private final ThreadPoolExecutor executor = new ThreadPoolExecutor(
            Math.max(2, Runtime.getRuntime().availableProcessors()/2),
            Math.max(4, Runtime.getRuntime().availableProcessors()),
            30, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1024),
            namedFactory("cfetch-"),
            new ThreadPoolExecutor.CallerRunsPolicy()
    );
    {
        executor.allowCoreThreadTimeOut(true);
    }

    // === Публичный метод по заданию ===
    public List<FinalResult> fetchAllDataAsync(List<String> ids) {
        long t0 = System.nanoTime();
        List<CompletableFuture<FinalResult>> futures = new ArrayList<>(ids.size());

        for (String id : ids) {
            // Два независимых запроса: meta (название) + цена в USD
            CompletableFuture<String> metaF = CompletableFuture
                    .supplyAsync(named(() -> fetchMeta(id), id), executor)
                    .handle((v, ex) -> ex == null ? v : null);

            CompletableFuture<Double> priceUsdF = CompletableFuture
                    .supplyAsync(named(() -> fetchPriceUsd(id), id), executor)
                    .handle((v, ex) -> ex == null ? v : null);

            // Третий независимый источник — курс валюты к локали (например, CHF)
            CompletableFuture<Double> fxF = CompletableFuture
                    .supplyAsync(named(() -> fetchFx("CHF"), id), executor)
                    .exceptionally(ex -> null);

            // Объединяем priceUsd + fx => priceLocal
            CompletableFuture<Double> priceLocalF = priceUsdF.thenCombine(fxF, (usd, fx) -> {
                if (usd == null || fx == null) return null;
                return usd * fx;
            });

            // Форматирование/обогащение (тяжёлая операция — выносим в thenApplyAsync)
            CompletableFuture<FinalResult> fin = metaF.thenCombine(priceLocalF, (title, priceLocal) -> {
                        boolean ok = title != null && priceLocal != null;
                        String notes = ok ? "" : "partial: " +
                                (title == null ? "meta_fail " : "") +
                                (priceLocal == null ? "price_or_fx_fail" : "");
                        return new FinalResult(id, title, priceLocal == null ? 0.0 : round(priceLocal), "CHF", notes.trim(), ok);
                    })
                    .thenApplyAsync(fr -> {
                        trace("formatting " + fr.id());
                        // например, бизнес-правило: минимальная цена не меньше 0.01
                        if (fr.priceLocal() < 0.01) {
                            return new FinalResult(fr.id(), fr.title(), 0.01, fr.currency(), fr.notes(), fr.ok());
                        }
                        return fr;
                    }, executor);

            // Финальная страховка: чтобы исключения не обрушили всё
            fin = fin.handle((v, ex) -> ex == null ? v :
                    new FinalResult(id, null, 0.0, "CHF", "exception:" + ex.getClass().getSimpleName(), false));

            futures.add(fin);
        }

        // Дождаться всех
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

        // Собрать результаты
        List<FinalResult> out = new ArrayList<>(futures.size());
        for (CompletableFuture<FinalResult> f : futures) out.add(f.join());

        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        trace("async total=" + ms + " ms");
        return out;
    }

    // Синхронная версия для сравнения времени
    public List<FinalResult> fetchAllDataSync(List<String> ids) {
        long t0 = System.nanoTime();
        List<FinalResult> out = new ArrayList<>(ids.size());
        for (String id : ids) {
            String title = null;
            Double usd = null;
            Double fx = null;
            try { title = fetchMeta(id); } catch (RuntimeException ignored) {}
            try { usd = fetchPriceUsd(id); } catch (RuntimeException ignored) {}
            try { fx = fetchFx("CHF"); } catch (RuntimeException ignored) {}
            Double local = (usd == null || fx == null) ? null : usd * fx;
            boolean ok = title != null && local != null;
            String notes = ok ? "" : "partial: " +
                    (title == null ? "meta_fail " : "") +
                    (local == null ? "price_or_fx_fail" : "");
            out.add(new FinalResult(id, title, local == null ? 0.0 : round(local), "CHF", notes.trim(), ok));
        }
        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        trace("sync  total=" + ms + " ms");
        return out;
    }

    // ===== Имитация внешних источников =====
    private static final SplittableRandom RND = new SplittableRandom();

    private String fetchMeta(String id) {
        trace("fetchMeta " + id);
        sleep(120, 260);
        failSometimes(10); // 10% фейла
        return "Title-" + id;
    }

    private Double fetchPriceUsd(String id) {
        trace("fetchPriceUsd " + id);
        sleep(150, 300);
        failSometimes(20); // 20% фейла
        return 50.0 + RND.nextDouble(0, 100);
    }

    private Double fetchFx(String currency) {
        trace("fetchFx " + currency);
        sleep(80, 180);
        failSometimes(10);
        // фиктивный курс: 0.98..1.05
        return 0.98 + RND.nextDouble(0, 0.07);
    }

    // ===== Helpers =====
    private static void sleep(int minMs, int maxMs) {
        try { Thread.sleep(RND.nextInt(minMs, maxMs + 1)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    private static void failSometimes(int percent) {
        if (RND.nextInt(100) < percent) throw new RuntimeException("simulated-io-error");
    }
    private static double round(double v) { return Math.round(v * 100.0) / 100.0; }

    private static Runnable named(Runnable r, String id) {
        return () -> { trace("run " + id); r.run(); };
    }
    private static <T> Supplier<T> named(Supplier<T> s, String id) {
        return () -> { trace("run " + id); return s.get(); };
    }
    private static void trace(String msg) {
        System.out.printf("[%s] %s%n", Thread.currentThread().getName(), msg);
    }

    public Executor executor() { return executor; }

    @PreDestroy @Override public void close() {
        executor.shutdownNow();
    }

    // Именованный ThreadFactory (daemon)
    private static ThreadFactory namedFactory(String prefix) {
        var seq = new java.util.concurrent.atomic.AtomicInteger(1);
        return r -> {
            Thread t = new Thread(r, prefix + seq.getAndIncrement());
            t.setDaemon(true);
            return t;
        };
    }
}
