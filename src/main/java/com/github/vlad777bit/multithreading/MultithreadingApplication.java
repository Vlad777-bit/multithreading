package com.github.vlad777bit.multithreading;

import com.github.vlad777bit.multithreading.states.*;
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
            Object lockBlocked = new Object();
            Object lockWaiting = new Object();

            // Вспомогательные потоки
            Thread lockHolder = new LockHolder(lockBlocked, 3000); // держит монитор 3 сек
            Thread notifier   = new Notifier(lockWaiting, 2000);   // разбудит waiting через 2 сек

            // Основные "демонстрируемые" потоки
            Thread blockedWorker      = new BlockedWorker(lockBlocked);         // попадёт в BLOCKED
            Thread waitingWorker      = new WaitingWorker(lockWaiting);         // попадёт в WAITING
            Thread timedSleepingWorker= new TimedSleepingWorker(1500, 3);       // попадёт в TIMED_WAITING

            // Печатаем стартовые состояния (NEW)
            System.out.println("=== Initial states (NEW) ===");
            States.printState(blockedWorker);
            States.printState(waitingWorker);
            States.printState(timedSleepingWorker);

            // Запускаем наблюдатель за состояниями (печатает только изменения)
            StateWatcher watcher = new StateWatcher(
                    new Thread[]{blockedWorker, waitingWorker, timedSleepingWorker},
                    150 /*ms between polls*/
            );
            Thread watcherThread = new Thread(watcher, "StateWatcher");
            watcherThread.setDaemon(true);
            watcherThread.start();

            // Стартуем помощников так, чтобы зафиксировать нужные состояния
            lockHolder.start();   // держит lockBlocked -> BlockedWorker застрянет в BLOCKED
            notifier.start();     // через 2 сек разбудит waiting

            // Стартуем демонстрационные потоки
            blockedWorker.start();
            waitingWorker.start();
            timedSleepingWorker.start();

            // Ждём завершения основных потоков
            blockedWorker.join();
            waitingWorker.join();
            timedSleepingWorker.join();

            // Завершаем watcher
            watcher.stopWatching();
            watcherThread.join(500);

            System.out.println("=== Done (TERMINATED) ===");
            States.printState(blockedWorker);
            States.printState(waitingWorker);
            States.printState(timedSleepingWorker);
        };
    }
}