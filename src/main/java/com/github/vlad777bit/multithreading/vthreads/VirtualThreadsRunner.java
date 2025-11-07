package com.github.vlad777bit.multithreading.vthreads;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;

public final class VirtualThreadsRunner {

    public static long runWithStructuredScope(int tasks, boolean verbose) throws Exception {
        long t0 = System.nanoTime();

        // ВАЖНО: ShutdownOnFailure БЕЗ <T> в JDK 21 preview
        try (StructuredTaskScope.ShutdownOnFailure scope =
                     new StructuredTaskScope.ShutdownOnFailure()) {

            List<StructuredTaskScope.Subtask<Void>> subs = new ArrayList<>(tasks);

            for (int i = 1; i <= tasks; i++) {
                final int id = i;
                var sub = scope.fork(() -> {
                    TaskWork.doIoLikeWork(id, verbose && id <= 20);
                    return (Void) null; // вернуть Void для корректного типа подзадачи
                });
                subs.add(sub);
            }

            scope.join();          // ждём все подзадачи
            scope.throwIfFailed(); // бросим, если кто-то упал
        }

        return System.nanoTime() - t0;
    }
}
