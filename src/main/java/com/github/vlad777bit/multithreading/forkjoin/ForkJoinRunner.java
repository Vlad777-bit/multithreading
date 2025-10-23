package com.github.vlad777bit.multithreading.forkjoin;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ForkJoinRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "forkjoincount")
    CommandLineRunner runForkJoinDemo(ForkJoinCounterService svc) {
        return args -> {
            int size = 1_000_000;       // объём данных (можно менять)
            int okPercent = 60;         // доля "ok" (можно менять)
            int batch = 10_000;         // порог разбиения на батчи (threshold)

            // Если есть реальные агрегированные элементы из твоих ДЗ — подставь их вместо generateData:
            List<AggregatedItem> data = svc.generateData(size, okPercent);
            System.out.printf("Data size: %,d items, ok≈%d%%%n", data.size(), okPercent);

            long seq = svc.countSequential(data);
            long fj  = svc.countForkJoin(data, batch);

            System.out.println("Counts equal: " + (seq == fj));
            System.out.println("=== DONE ===");
        };
    }
}
