package com.github.vlad777bit.multithreading.cf;

import com.github.vlad777bit.multithreading.cf.model.FinalResult;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CompletableFutureRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "cfetch")
    CommandLineRunner runCfDemo(AsyncAggregatorService svc) {
        return args -> {
            List<String> ids = List.of("A01", "A02", "A03", "A04", "A05", "A06", "A07", "A08");
            System.out.println("\n=== ASYNC ===");
            List<FinalResult> asyncRes = svc.fetchAllDataAsync(ids);
            asyncRes.forEach(r -> System.out.printf("%s | %s | %.2f %s | %s | ok=%s%n",
                    r.id(), r.title(), r.priceLocal(), r.currency(), r.notes(), r.ok()));

            System.out.println("\n=== SYNC (for comparison) ===");
            List<FinalResult> syncRes = svc.fetchAllDataSync(ids);
            syncRes.forEach(r -> System.out.printf("%s | %s | %.2f %s | %s | ok=%s%n",
                    r.id(), r.title(), r.priceLocal(), r.currency(), r.notes(), r.ok()));

            System.out.println("\n=== DONE ===");
        };
    }
}
