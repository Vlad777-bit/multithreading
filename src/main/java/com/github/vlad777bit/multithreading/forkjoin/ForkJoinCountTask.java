package com.github.vlad777bit.multithreading.forkjoin;

import java.util.List;
import java.util.concurrent.RecursiveTask;

/**
 * Рекурсивная задача подсчёта количества элементов, удовлетворяющих предикату (здесь: item.ok()).
 * Разбиение на батчи: если размер диапазона > threshold, сплитим на две подзадачи.
 */
public class ForkJoinCountTask extends RecursiveTask<Long> {
    private final List<AggregatedItem> data;
    private final int from;
    private final int to;        // exclusive
    private final int threshold; // батч

    public ForkJoinCountTask(List<AggregatedItem> data, int from, int to, int threshold) {
        this.data = data;
        this.from = from;
        this.to = to;
        this.threshold = threshold;
    }

    @Override
    protected Long compute() {
        int len = to - from;
        if (len <= threshold) {
            long cnt = 0;
            for (int i = from; i < to; i++) {
                if (data.get(i).ok()) cnt++;
            }
            return cnt;
        }
        int mid = from + len / 2;
        ForkJoinCountTask left  = new ForkJoinCountTask(data, from, mid, threshold);
        ForkJoinCountTask right = new ForkJoinCountTask(data, mid, to, threshold);
        left.fork();                    // асинхронно запустить левую
        long rightRes = right.compute();// посчитать правую в текущем потоке
        long leftRes  = left.join();    // дождаться левой
        return leftRes + rightRes;
    }
}
