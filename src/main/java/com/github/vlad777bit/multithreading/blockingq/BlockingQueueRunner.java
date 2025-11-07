package com.github.vlad777bit.multithreading.blockingq;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.util.List;

@Configuration
public class BlockingQueueRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "blockingq")
    CommandLineRunner runBlockingQ() {
        return args -> {
            // Примерный набор URL (можешь подставить свои)
            List<URI> urls = List.of(
                    URI.create("https://example.com"),
                    URI.create("https://httpbin.org/get"),
                    URI.create("https://httpbin.org/html"),
                    URI.create("https://www.wikipedia.org"),
                    URI.create("https://www.google.com/robots.txt"),
                    URI.create("https://api.github.com")
            );

            int producers = 2;
            int consumers = Math.max(2, Runtime.getRuntime().availableProcessors());
            int capacity  = 100;

            try (BlockingQueueServer server = new BlockingQueueServer(consumers, producers, capacity)) {
                long t0 = System.currentTimeMillis();
                server.start(urls);
                long elapsed = System.currentTimeMillis() - t0;

                System.out.println("\n=== Summary ===");
                System.out.printf("OK=%d, FAIL=%d, time=%d ms%n", server.ok(), server.fail(), elapsed);
            }
        };
    }
}
