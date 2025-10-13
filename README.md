# Deadlock, Livelock, Starvation — демонстрация и предотвращение

## Цель
Показать воспроизводимые примеры Deadlock/Livelock/Starvation и способы их диагностики и предотвращения.

## Среда
Java 17, Spring Boot (CLI), запуск: `--app.mode=deadlock|livelock|starvation`.

## Этапы
1. **Deadlock**: два потока захватывают `resourceA` и `resourceB` в противоположном порядке → зависание.
2. **Диагностика**: `jstack -l <PID>` или `kill -3 <PID>` для дампа. В дампе — секция `Found one Java-level deadlock`.  
   Источники: Oracle jstack; Troubleshooting hangs. [1][2]
3. **Livelock**: два «вежливых» потока постоянно отступают, активно меняя состояние, но прогресса нет. [3]
4. **Starvation**: нечестная блокировка/приоритет приводит к тому, что один поток почти не получает CPU/lock. [4]
5. **Предотвращение**:
    - Deadlock: глобальный порядок захвата/таймауты/разбиение крит. секций. [5]
    - Livelock: таймауты, случайный backoff, лимиты ретраев. [3]
    - Starvation: справедливые блокировки (`ReentrantLock(true)`), избегать завышенных приоритетов. [4]

## Промежуточные результаты
- Deadlock: приложение зависло, в дампе `Found one Java-level deadlock`, указаны два потока, каждый BLOCKED, ждёт монитор другого.
- Livelock: потоки активны (RUNNABLE), но работа не движется; по завершении демонстрации — нет результата.
- Starvation: счётчик «Starved acquired lock times» мал/ноль, тогда как «hog» держит lock почти постоянно.

## Вставка из jstack (фрагмент)

- "Т1-A-then-B" ... waiting to lock <0xA> owned by "Т2-B-then-A"
- "Т2-B-then-A" ... waiting to lock <0xB> owned by "Т1-A-then-B"

## Выводы
- Deadlock устраняется упорядочением захватов и/или таймаутами.
- Livelock устраняется таймаутами/рандомизацией/backoff.
- Starvation уменьшается справедливыми блокировками и отказом от «игры приоритетами».

## Ссылки
[1] Oracle: `jstack` (Java 17) — описание и синтаксис.  
[2] Oracle: Troubleshoot process hangs and loops.  
[3] Oracle Tutorial: Starvation and Livelock — определения и примеры.  
[4] Про приоритеты и риск starvation.  
[5] Стратегия lock ordering для предотвращения deadlock.
