# Multithreading Demo (Spring Boot, Java 17, Gradle Groovy)

Демонстрационное приложение по теме **«Основы потоков»**: два способа создания потоков (**наследование `Thread`** и **реализация `Runnable`**), вывод имени/порядкового номера и печать списка активных потоков.

## Что делает кратко
- При старте приложения создаются два потока:
  - `CounterWorker` — класс `CounterThread` (**extends Thread**).
  - `LoggerThread` — объект `Thread(new LoggerTask(...))`, где `LoggerTask` (**implements Runnable**).
- Каждый поток выводит в консоль **имя** и **порядковый номер** шага.
- После запуска потоков приложение печатает **список активных потоков** (имя, id, состояние, daemon).
- Приложение дожидается завершения обоих потоков и завершает работу.

---

## Архитектура и основные классы

```
src/main/java/com/github/vlad777bit/multithreading
├─ MultithreadingApplication.java        # Spring Boot entrypoint + CommandLineRunner
├─ service/
│  └─ CounterService.java                # Простой сервис: печать "[name] step #i"
├─ tasks/
│  ├─ CounterThread.java                 # Способ 1: extends Thread
│  └─ LoggerTask.java                    # Способ 2: implements Runnable
└─ util/
   └─ ThreadDump.java                    # Вывод списка активных потоков
```

### Потоки
- **CounterThread** (`extends Thread`): принимает имя потока, лимит шагов и паузу между шагами; внутри использует `CounterService`.
- **LoggerTask** (`implements Runnable`): принимает лимит шагов и паузу; имя берёт из `Thread.currentThread().getName()`.

### Вывод активных потоков
- Класс **`ThreadDump`** использует `Thread.getAllStackTraces().keySet()` для получения списка потоков, фильтрует живые и выводит:
  ```
  name=<имя> id=<id> state=<состояние> daemon=<true|false>
  ```

---

## Сборщик и зависимости

- **Java:** 17 (Gradle Toolchain)
- **Сборщик:** **Gradle (Groovy DSL)** — wrapper `./gradlew`
- **Фреймворк:** Spring Boot 3.3.x
- **Зависимости:**
  - `org.springframework.boot:spring-boot-starter` — базовая инфраструктура приложения
  - `org.springframework.boot:spring-boot-starter-test` — тестирование (опционально)

### build.gradle (ключевые фрагменты)
```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.3.4'
    id 'io.spring.dependency-management' version '1.1.6'
}

group = 'com.github.vlad777bit'
version = '0.0.1-SNAPSHOT'

java {
    toolchain { languageVersion = JavaLanguageVersion.of(17) }
}

repositories { mavenCentral() }

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}

tasks.withType(Test).configureEach {
    useJUnitPlatform()
}
```

---

## Как запустить

```bash
# запуск из исходников
./gradlew bootRun

# сборка jar и запуск
./gradlew clean build
java -jar build/libs/multithreading-0.0.1-SNAPSHOT.jar
```

> Требуется установленный JDK 17 (Gradle toolchain может подтянуть нужную версию, если настроено).

---

## Ожидаемый вывод (пример)

```
[CounterWorker] step #1
[LoggerThread] log #1
[CounterWorker] step #2
[LoggerThread] log #2
...

=== Активные потоки (фрагмент) ===
name=CounterWorker                  id=23    state=RUNNABLE      daemon=false
name=LoggerThread                   id=24    state=TIMED_WAITING daemon=false
name=main                           id=1     state=RUNNABLE      daemon=false
...

=== Завершено ===
```

---

## Настройки и параметры

- Число итераций и задержки задаются при создании потоков в `MultithreadingApplication#demo()`:
  ```java
  Thread counterWorker = new CounterThread("CounterWorker", 5, 200); // 5 шагов, 200 мс
  Thread loggerThread  = new Thread(new LoggerTask(5, 300), "LoggerThread"); // 5 шагов, 300 мс
  ```
- При необходимости можно изменить имена потоков на более предметные (например, `ProducerThread`, `ConsumerThread`).

---

## Чек-лист самопроверки (под задание)

- [x] Реализованы оба способа создания потоков: **extends Thread** и **implements Runnable**  
- [x] Потоки выводят **имя** и **порядковый номер**  
- [x] Выводится **список всех активных потоков** (имя/id/состояние/daemon)  
- [x] Исходники структурированы; запуск через Gradle; краткий README приложен  

---

## Лицензия
MIT / Apache-2.0 (на выбор проекта).
