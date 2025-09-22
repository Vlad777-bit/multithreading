package com.github.vlad777bit.multithreading.collector;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CollectorRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "collector")
    CommandLineRunner runCollector() {
        return args -> {
            int producersN = 4;
            int consumersN = 3;
            int itemsPerProducer = 5_000;
            DataCollector dc = new DataCollector(500);

            Thread[] producers = new Thread[producersN];
            Thread[] consumers = new Thread[consumersN];

            for (int i = 0; i < producersN; i++)
                producers[i] = new Producer(dc, itemsPerProducer, "Producer-" + (i+1));
            for (int i = 0; i < consumersN; i++)
                consumers[i] = new Consumer(dc, "Consumer-" + (i+1));

            long t0 = System.currentTimeMillis();
            for (Thread p : producers) p.start();
            for (Thread c : consumers) c.start();

            for (Thread p : producers) p.join();

            // когда все продюсеры закончились — даём потребителям время добрать очередь и завершаем
            Thread.sleep(500);
            for (Thread c : consumers) c.interrupt();
            for (Thread c : consumers) c.join();

            long elapsed = System.currentTimeMillis() - t0;
            System.out.printf("Processed unique keys: %d, sumValues=%d, time=%d ms%n",
                    dc.getProcessedCount(), dc.getSumValues(), elapsed);
        };
    }
}
