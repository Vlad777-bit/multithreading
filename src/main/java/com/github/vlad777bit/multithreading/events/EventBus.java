package com.github.vlad777bit.multithreading.events;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class EventBus implements AutoCloseable {

    // Топик -> список подписчиков (потокобезопасный снимок для чтения)
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Subscriber>> subs = new ConcurrentHashMap<>();

    // Очередь событий (backpressure)
    private final LinkedBlockingQueue<Event> queue;

    // Диспетчер: пул рабочих потоков для доставки событий
    private final ThreadPoolExecutor dispatcher;

    // Отдельный поток-пуллер, снимает события из очереди и отдаёт в dispatcher
    private final ExecutorService puller;

    // Служебный планировщик для метрик/очистки
    private final ScheduledExecutorService scheduler;

    // Метрики
    private final AtomicLong published = new AtomicLong();
    private final AtomicLong delivered = new AtomicLong();
    private final AtomicLong dropped   = new AtomicLong();
    private final AtomicLong errors    = new AtomicLong();

    public EventBus(int workers, int queueCapacity) {
        this.queue = new LinkedBlockingQueue<>(queueCapacity);

        this.dispatcher = new ThreadPoolExecutor(
                workers, workers,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(), // очередь доставок подписчикам
                namedFactory("event-dispatcher-")
        );

        // один пуллер достаточно: он перекладывает из общей очереди в пул
        this.puller = Executors.newSingleThreadExecutor(namedFactory("event-puller-"));
        this.scheduler = Executors.newSingleThreadScheduledExecutor(namedFactory("event-scheduler-"));

        startPullLoop();
        startMetricsLogger();
    }

    /** Подписаться на топик. */
    public void subscribe(String topic, Subscriber s) {
        subs.computeIfAbsent(topic, t -> new CopyOnWriteArrayList<>()).add(s);
    }

    /** Отписаться. */
    public void unsubscribe(String topic, Subscriber s) {
        List<Subscriber> list = subs.get(topic);
        if (list != null) list.remove(s);
    }

    /** Публикация события (не блокирующая: если очередь переполнена — событие дропается). */
    public boolean publish(Event e) {
        Objects.requireNonNull(e, "event");
        boolean offered = queue.offer(e); // не block, чтобы не зависать продюсеров
        if (offered) published.incrementAndGet();
        else dropped.incrementAndGet();
        return offered;
    }

    /** Метрики. */
    public long published() { return published.get(); }
    public long delivered() { return delivered.get(); }
    public long dropped()   { return dropped.get(); }
    public long errors()    { return errors.get();  }

    /** Запустить бесконечный цикл чтения из очереди и распределения по подписчикам. */
    private void startPullLoop() {
        puller.submit(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Event e = queue.take(); // блокирующее ожидание события
                    List<Subscriber> list = subs.get(e.topic());
                    if (list == null || list.isEmpty()) {
                        // никто не подписан — считаем доставленным «в никуда»
                        delivered.incrementAndGet();
                        continue;
                    }
                    for (Subscriber s : list) {
                        dispatcher.submit(() -> {
                            try {
                                s.onEvent(e);
                                delivered.incrementAndGet();
                            } catch (Exception ex) {
                                errors.incrementAndGet();
                            }
                        });
                    }
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /** Периодический лог метрик. */
    private void startMetricsLogger() {
        scheduler.scheduleAtFixedRate(() -> {
            System.out.printf("[metrics] published=%d, delivered=%d, dropped=%d, errors=%d, queueSize=%d%n",
                    published(), delivered(), dropped(), errors(), queue.size());
        }, 1, 2, TimeUnit.SECONDS);
    }

    /** Удобно закрывать из @PreDestroy. */
    @Override public void close() {
        scheduler.shutdownNow();
        puller.shutdownNow();
        dispatcher.shutdown();
        try {
            dispatcher.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /** Именованный ThreadFactory (daemon=false для наглядности). */
    private static ThreadFactory namedFactory(String prefix) {
        var seq = new java.util.concurrent.atomic.AtomicInteger(1);
        return r -> {
            Thread t = new Thread(r, prefix + seq.getAndIncrement());
            t.setDaemon(false);
            return t;
        };
    }
}
