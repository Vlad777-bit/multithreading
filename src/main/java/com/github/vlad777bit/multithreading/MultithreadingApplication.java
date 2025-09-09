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

    @Bean
    CommandLineRunner demo() {
        return args -> {
            // 1) Поток через наследование Thread
            Thread counterWorker = new CounterThread("CounterWorker", 5, 200);

            // 2) Поток через реализацию Runnable
            Thread loggerThread = new Thread(new LoggerTask(5, 300), "LoggerThread");

            counterWorker.start();
            loggerThread.start();

            // небольшая пауза — чтобы потоки успели стартовать до дампа
            Thread.sleep(120);

            System.out.println("\n=== Активные потоки (фрагмент) ===");
            ThreadDump.printActiveThreads();

            // дожидаемся завершения пользовательских потоков
            counterWorker.join();
            loggerThread.join();

            System.out.println("\n=== Завершено ===");
        };
    }
}