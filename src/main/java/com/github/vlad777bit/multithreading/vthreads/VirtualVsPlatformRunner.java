package com.github.vlad777bit.multithreading.vthreads;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VirtualVsPlatformRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "vthreads")
    CommandLineRunner runVThreadsCompare() {
        return args -> {
            int tasks = 10_000;        // по заданию
            boolean verbose = false;   // чтобы не печатать 10к строк, включи при необходимости

            System.out.printf("Running %,d tasks (I/O-like %s ms) ...%n", tasks, "5–15");

            // 1) Виртуальные потоки + StructuredTaskScope
            long vNs;
            try {
                vNs = VirtualThreadsRunner.runWithStructuredScope(tasks, verbose);
            } catch (Exception e) {
                System.out.println("Virtual run failed: " + e);
                vNs = -1;
            }

            // 2) Платформенные потоки (new Thread)
            long pNs;
            try {
                pNs = PlatformThreadsRunner.runWithClassicThreads(tasks, verbose);
            } catch (OutOfMemoryError oom) {
                System.out.println("Platform run OOM: " + oom);
                pNs = -1;
            }

            System.out.println("\n=== Summary (lower is better) ===");
            if (vNs >= 0) System.out.printf("Virtual threads + StructuredTaskScope: %.1f ms%n", vNs / 1e6);
            else          System.out.println("Virtual threads + StructuredTaskScope: FAILED");

            if (pNs >= 0) System.out.printf("Platform threads (new Thread)    : %.1f ms%n", pNs / 1e6);
            else          System.out.println("Platform threads (new Thread)    : FAILED");

            System.out.println("\nTips:");
            System.out.println("- Virtual threads масштабируются на десятки/сотни тысяч I/O-подобных задач.");
            System.out.println("- Платформенные потоки на 10k задач могут быть медленнее и/или упереться в ресурсы.");
        };
    }
}
