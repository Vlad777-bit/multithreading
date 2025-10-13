package com.github.vlad777bit.multithreading.contention;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ContentionRunner {

    @Bean @ConditionalOnProperty(name="app.mode", havingValue="deadlock")
    CommandLineRunner deadlockRun() {
        return args -> {
            System.out.println("Starting DEADLOCK demo...");
            new DeadlockDemo().run(); // намеренно зависнет
        };
    }

    @Bean @ConditionalOnProperty(name="app.mode", havingValue="livelock")
    CommandLineRunner livelockRun() {
        return args -> {
            System.out.println("Starting LIVELOCK demo (5s)...");
            new LivelockDemo().run(5000);
        };
    }

    @Bean @ConditionalOnProperty(name="app.mode", havingValue="starvation")
    CommandLineRunner starvationRun() {
        return args -> {
            System.out.println("Starting STARVATION demo (5s)...");
            new StarvationDemo().run(5000);
        };
    }
}
