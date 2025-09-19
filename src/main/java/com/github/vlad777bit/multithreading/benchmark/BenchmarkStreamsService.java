package com.github.vlad777bit.multithreading.benchmark;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

@Service
public class BenchmarkStreamsService {

    private static final int SIZE = 1_000_000; // миллион элементов
    private static final int WARMUP = 2;       // разогрев JIT
    private static final int RUNS = 5;         // число замеров

    public void runBenchmark() {
        // 1) Данные
        List<Integer> data = generateRandomList(SIZE, 42L);
        System.out.printf("Generated %,d integers%n", data.size());

        // 2) Warmup
        for (int i = 0; i < WARMUP; i++) {
            long s1 = sequentialPipeline(data);
            long s2 = parallelPipeline(data);
            if (s1 != s2) {
                throw new IllegalStateException("Warmup sums differ: seq=" + s1 + ", par=" + s2);
            }
        }

        // 3) Измерения
        long[] seqTimes = new long[RUNS];
        long[] parTimes = new long[RUNS];

        long seqSumRef = -1;
        long parSumRef = -1;

        for (int i = 0; i < RUNS; i++) {
            Result r1 = timed(() -> sequentialPipeline(data));
            Result r2 = timed(() -> parallelPipeline(data));
            seqTimes[i] = r1.nanos;
            parTimes[i] = r2.nanos;

            if (seqSumRef == -1) seqSumRef = r1.value;
            if (parSumRef == -1) parSumRef = r2.value;

            if (r1.value != r2.value) {
                throw new IllegalStateException("Sums differ on run " + (i + 1) + ": seq=" + r1.value + ", par=" + r2.value);
            }

            System.out.printf("Run #%d: seq=%d ms, par=%d ms, sum=%d%n",
                    i + 1, toMs(r1.nanos), toMs(r2.nanos), r1.value);
        }

        // 4) Сводка
        System.out.println("\n=== Summary ===");
        System.out.printf("Sequential avg=%d ms, best=%d ms%n", avgMs(seqTimes), minMs(seqTimes));
        System.out.printf("Parallel   avg=%d ms, best=%d ms%n", avgMs(parTimes), minMs(parTimes));
        System.out.printf("Result sum check: seq=%d, par=%d (equal=%s)%n",
                seqSumRef, parSumRef, (seqSumRef == parSumRef));

        int cores = Runtime.getRuntime().availableProcessors();
        System.out.printf("Available processors: %d%n", cores);
        System.out.printf("ForkJoin common parallelism (approx): %d%n", Math.max(1, cores - 1));
        System.out.println("Tip: change with -Djava.util.concurrent.ForkJoinPool.common.parallelism=N");
    }

    // ==== Пайплайны ====

    private long sequentialPipeline(List<Integer> list) {
        return list.stream()
                .filter(n -> (n & 1) == 0)   // только чётные
                .mapToLong(n -> n * 2L)      // умножаем на 2 (long, чтобы не переполниться)
                .sum();
    }

    private long parallelPipeline(List<Integer> list) {
        return list.parallelStream()
                .filter(n -> (n & 1) == 0)
                .mapToLong(n -> n * 2L)
                .sum();
    }

    // ==== Утилиты ====

    private static List<Integer> generateRandomList(int size, long seed) {
        ArrayList<Integer> list = new ArrayList<>(size);
        SplittableRandom rnd = new SplittableRandom(seed);
        for (int i = 0; i < size; i++) {
            list.add(rnd.nextInt(1, 1_000_000));
        }
        return list;
    }

    private static Result timed(SupplierWithLong supplier) {
        long t0 = System.nanoTime();
        long v = supplier.getAsLong();
        long t1 = System.nanoTime();
        return new Result(v, t1 - t0);
    }

    private static long toMs(long nanos) {
        return TimeUnit.NANOSECONDS.toMillis(nanos);
    }

    private static long avgMs(long[] nanos) {
        long s = 0;
        for (long n : nanos) s += n;
        return toMs(s / nanos.length);
    }

    private static long minMs(long[] nanos) {
        long m = Long.MAX_VALUE;
        for (long n : nanos) m = Math.min(m, n);
        return toMs(m);
    }

    private interface SupplierWithLong { long getAsLong(); }

    private static class Result {
        final long value; final long nanos;
        Result(long value, long nanos) { this.value = value; this.nanos = nanos; }
    }
}
