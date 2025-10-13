package com.github.vlad777bit.multithreading.executors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
public class ExecutorsRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "executors")
    CommandLineRunner runAllExecutorsDemos() {
        return args -> {
            // 1) Future + cancel()
            LongTaskDemo.runCancellationDemo();

            // 2) invokeAll()
            InvokeAllDemo.runInvokeAllDemo();

            // 3) ScheduledExecutorService
            ScheduledTasksDemo.runScheduledDemo();

            // 4) PeriodicDataAggregator — 3 запуска каждые 2 сек
            System.out.println("\n=== PeriodicDataAggregator ===");
            try (PeriodicDataAggregator agg = new PeriodicDataAggregator(
                    Duration.ofSeconds(2),
                    Math.max(2, Runtime.getRuntime().availableProcessors()),
                    List.of("USD", "EUR", "CHF", "BTC", "ETH", "XAU")
            )) {
                agg.start(3);
            }

            // аккуратно завершаем приложение
            System.out.println("\n=== DONE ===");
        };
    }
}
