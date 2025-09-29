package com.github.vlad777bit.multithreading;

import com.github.vlad777bit.multithreading.tasks.CounterThread;
import com.github.vlad777bit.multithreading.tasks.LoggerTask;
import com.github.vlad777bit.multithreading.util.ThreadDump;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MultithreadingApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultithreadingApplication.class, args);
    }
}