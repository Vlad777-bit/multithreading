package com.github.vlad777bit.multithreading.forkjoin;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

@Service
public class ForkJoinCounterService {

    /**
     * Генерация тестового набора.
     * Если в проекте уже есть «агрегированные элементы» из прошлых ДЗ — подайте их сюда вместо генерации.
     */
    public List<AggregatedItem> generateData(int size, int okPercent) {
        SplittableRandom rnd = new SplittableRandom();
        List<AggregatedItem> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            boolean ok = rnd.nextInt(100) < okPercent;
            list.add(new AggregatedItem("ID-" + (i + 1), ok));
        }
        return list;
    }

    /** Последовательный подсчёт для сравнения. */
    public long countSequential(List<AggregatedItem> data) {
        long t0 = System.nanoTime();
        long cnt = data.stream().filter(AggregatedItem::ok).count();
        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        System.out.printf("Sequential: count=%d, time=%d ms%n", cnt, ms);
        return cnt;
    }

    /** Подсчёт через Fork/Join с батчем threshold. */
    public long countForkJoin(List<AggregatedItem> data, int threshold) {
        ForkJoinPool pool = new ForkJoinPool(Math.max(1, Runtime.getRuntime().availableProcessors()));
        long t0 = System.nanoTime();
        long cnt = pool.invoke(new ForkJoinCountTask(data, 0, data.size(), threshold));
        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        System.out.printf("ForkJoin   : count=%d, batch=%d, parallelism=%d, time=%d ms%n",
                cnt, threshold, pool.getParallelism(), ms);
        pool.shutdown();
        return cnt;
    }
}
