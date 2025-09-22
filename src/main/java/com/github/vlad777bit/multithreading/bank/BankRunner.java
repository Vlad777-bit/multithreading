package com.github.vlad777bit.multithreading.bank;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BankRunner {

    @Bean
    @ConditionalOnProperty(name = "app.mode", havingValue = "account-bench")
    CommandLineRunner runBankBench() {
        return args -> {
            int accounts = 100;
            int threads  = Runtime.getRuntime().availableProcessors();
            int opsPerThread = 200_000;
            long initialPerAcc = 1_000_000L;

            System.out.printf("Accounts=%d, Threads=%d, Ops/Thread=%d%n", accounts, threads, opsPerThread);

            var safe = TransfersBenchmark.runSafe(accounts, threads, opsPerThread, initialPerAcc);
            System.out.printf("SAFE   : time=%d ms, total=%d (invariant OK)%n", safe.timeMs, safe.total);

            var unsafe = TransfersBenchmark.runUnsafe(accounts, threads, opsPerThread, initialPerAcc);
            System.out.printf("UNSAFE : time=%d ms, total=%d (may be corrupted)%n", unsafe.timeMs, unsafe.total);
        };
    }
}
