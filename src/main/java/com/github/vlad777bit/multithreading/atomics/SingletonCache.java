package com.github.vlad777bit.multithreading.atomics;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Потокобезопасный singleton-кэш на AtomicReference.
 * При первом обращении атомарно инициализирует значение, дальше возвращает его.
 */
public class SingletonCache<T> {
    private final AtomicReference<T> ref = new AtomicReference<>(null);

    public T getOrInit(Supplier<T> supplier) {
        T cur = ref.get();
        if (cur != null) return cur;
        T created = supplier.get();
        // CAS: только один поток установит значение; остальные увидят готовое
        if (ref.compareAndSet(null, created)) {
            return created;
        } else {
            return ref.get();
        }
    }

    public T get() { return ref.get(); }

    public void clear() { ref.set(null); }
}
