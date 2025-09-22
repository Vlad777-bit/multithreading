package com.github.vlad777bit.multithreading.bank;

import java.util.SplittableRandom;
import java.util.concurrent.CountDownLatch;

public class TransfersBenchmark {

    public static class Result {
        public final long timeMs;
        public final long total;
        public Result(long timeMs, long total) { this.timeMs = timeMs; this.total = total; }
    }

    public static Result runSafe(int accounts, int threads, int opsPerThread, long initialPerAcc) throws InterruptedException {
        BankAccount[] accs = create(accounts, initialPerAcc);
        long expectedTotal = accounts * initialPerAcc;

        long t0 = System.currentTimeMillis();
        runWorkers(accs, threads, opsPerThread, true);
        long time = System.currentTimeMillis() - t0;

        long total = BankAccount.total(accs);
        if (total != expectedTotal) {
            throw new IllegalStateException("Invariant broken in SAFE run: " + total + " != " + expectedTotal);
        }
        return new Result(time, total);
    }

    public static Result runUnsafe(int accounts, int threads, int opsPerThread, long initialPerAcc) throws InterruptedException {
        BankAccount[] accs = create(accounts, initialPerAcc);
        long expectedTotal = accounts * initialPerAcc;

        long t0 = System.currentTimeMillis();
        runWorkers(accs, threads, opsPerThread, false);
        long time = System.currentTimeMillis() - t0;

        long total = BankAccount.total(accs);
        // здесь не бросаем исключение — хотим показать возможную порчу баланса
        return new Result(time, total);
    }

    private static BankAccount[] create(int n, long init) {
        BankAccount[] a = new BankAccount[n];
        for (int i = 0; i < n; i++) a[i] = new BankAccount(i+1, init);
        return a;
    }

    private static void runWorkers(BankAccount[] accs, int threads, int opsPerThread, boolean safe) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            new Thread(() -> {
                SplittableRandom rnd = new SplittableRandom();
                for (int i = 0; i < opsPerThread; i++) {
                    int from = rnd.nextInt(accs.length);
                    int to   = rnd.nextInt(accs.length);
                    if (from == to) continue;
                    long amount = rnd.nextLong(1, 100);
                    if (safe) BankAccount.transferSafe(accs[from], accs[to], amount);
                    else      BankAccount.transferUnsafe(accs[from], accs[to], amount);
                }
                latch.countDown();
            }, "Worker-" + (t+1)).start();
        }
        latch.await();
    }
}
