package com.github.vlad777bit.multithreading.httpbench;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
public class HttpBenchRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "httpbench")
    CommandLineRunner runHttpBench() {
        return args -> {
            // 1) Список URL (можно передать в Program args через --urls=...,...)
            List<URI> uris = parseUrlsArg(args);
            if (uris.isEmpty()) {
                uris = defaultUrls();
            }

            // 2) Настройки пула и таймаутов
            int cores = Runtime.getRuntime().availableProcessors();
            int core = Math.min(cores, 8);
            int max  = Math.max(core, cores * 2);
            int queue = 1000;
            Duration keepAlive = Duration.ofSeconds(30);
            Duration timeout   = Duration.ofSeconds(5);

            System.out.printf("URLs: %d | pool core=%d max=%d queue=%d | timeout=%ds%n",
                    uris.size(), core, max, queue, timeout.toSeconds());

            // 3) Запуск
            List<HttpBenchResult> results;
            try (HttpBench bench = new HttpBench(core, max, queue, keepAlive, timeout)) {
                long t0 = System.currentTimeMillis();
                results = bench.run(uris, timeout);
                long elapsed = System.currentTimeMillis() - t0;

                // 4) Итоги по каждому URL
                System.out.println("\n=== Results per URL ===");
                results.forEach(r -> System.out.println(" - " + r));

                // 5) Сводка
                long ok = results.stream().filter(HttpBenchResult::ok).count();
                long fail = results.size() - ok;
                long min = results.stream().mapToLong(r -> r.durationMs).min().orElse(0);
                long maxDur = results.stream().mapToLong(r -> r.durationMs).max().orElse(0);
                double avg = results.stream().mapToLong(r -> r.durationMs).average().orElse(0);
                System.out.println("\n=== Summary ===");
                System.out.printf("Total: %d | OK: %d | FAIL: %d%n", results.size(), ok, fail);
                System.out.printf("Latency ms: min=%d | avg=%.1f | max=%d%n", min, avg, maxDur);
                System.out.printf("Wall time: %d ms%n", elapsed);
            }
        };
    }

    private static List<URI> parseUrlsArg(String[] args) {
        // ожидаем аргумент вида --urls=https://a,...,https://b
        for (String a : args) {
            if (a.startsWith("--urls=")) {
                String csv = a.substring("--urls=".length());
                String[] parts = csv.split(",");
                List<URI> list = new ArrayList<>();
                for (String p : parts) {
                    try { list.add(URI.create(p.trim())); } catch (Exception ignored) {}
                }
                return list;
            }
        }
        return List.of();
    }

    private static List<URI> defaultUrls() {
        return Arrays.asList(
                URI.create("https://api.github.com"),
                URI.create("https://api.spacexdata.com/v4/launches/latest"),
                URI.create("https://httpbin.org/status/200"),
                URI.create("https://httpbin.org/status/204"),
                URI.create("https://httpbin.org/status/301"),
                URI.create("https://httpbin.org/delay/1"),
                URI.create("https://httpbin.org/uuid"),
                URI.create("https://httpbin.org/get"),
                URI.create("https://worldtimeapi.org/api/timezone/Etc/UTC"),
                URI.create("https://catfact.ninja/fact"),
                URI.create("https://dog.ceo/api/breeds/image/random"),
                URI.create("https://randomuser.me/api/"),
                URI.create("https://ipapi.co/json/"),
                URI.create("https://api.coindesk.com/v1/bpi/currentprice.json"),
                URI.create("https://www.google.com/robots.txt"),
                URI.create("https://www.cloudflare.com/cdn-cgi/trace"),
                URI.create("https://www.wikipedia.org"),
                URI.create("https://www.boredapi.com/api/activity"),
                URI.create("https://api.agify.io/?name=michael"),
                URI.create("https://api.zippopotam.us/us/90210")
        );
    }
}
