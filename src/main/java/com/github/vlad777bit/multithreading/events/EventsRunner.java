package com.github.vlad777bit.multithreading.events;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.atomic.AtomicLong;

@Configuration
public class EventsRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "events")
    CommandLineRunner runEventsDemo() {
        return args -> {
            // Настройки системы событий
            int workers = Math.max(2, Runtime.getRuntime().availableProcessors()); // доставщики
            int queueCapacity = 10_000;

            try (EventBus bus = new EventBus(workers, queueCapacity);
                 EventProducers producers = new EventProducers(4)) {

                String topic = "user.activity";

                // Подписчики
                AtomicLong logCount = new AtomicLong();
                AtomicLong slowCount = new AtomicLong();

                bus.subscribe(topic, EventSubscribers.loggingSubscriber("logger", logCount));
                bus.subscribe(topic, EventSubscribers.slowSubscriber("slow-analytics", 2, slowCount));

                // Продюсеры: 4 производителя * 50_000 сообщений = 200К
                producers.start(bus, topic, 50_000);

                // Подождём, пока очередь и доставки закончатся (демо, грубо)
                Thread.sleep(4_000);
                System.out.println("\n=== Summary (intermediate) ===");
                System.out.printf("published=%d, delivered=%d, dropped=%d, errors=%d%n",
                        bus.published(), bus.delivered(), bus.dropped(), bus.errors());

                // Дадим добрать «медленному» подписчику
                Thread.sleep(4_000);
                System.out.println("\n=== Summary (final) ===");
                System.out.printf("published=%d, delivered=%d, dropped=%d, errors=%d%n",
                        bus.published(), bus.delivered(), bus.dropped(), bus.errors());
                System.out.printf("logger processed=%d, slow-analytics processed=%d%n", logCount.get(), slowCount.get());

                System.out.println("=== DONE ===");
            }
        };
    }
}
