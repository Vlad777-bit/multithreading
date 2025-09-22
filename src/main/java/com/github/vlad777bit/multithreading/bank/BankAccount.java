package com.github.vlad777bit.multithreading.bank;

public class BankAccount {
    private final int id; // фиксированный порядок блокировок
    private long balance;

    public BankAccount(int id, long initial) {
        this.id = id;
        this.balance = initial;
    }

    public int id() { return id; }

    public synchronized long getBalance() { return balance; }

    public synchronized void deposit(long amount) { balance += amount; }

    public synchronized void withdraw(long amount) { balance -= amount; }

    /** Безопасный перевод с упорядоченным захватом блоков (deadlock-free). */
    public static void transferSafe(BankAccount from, BankAccount to, long amount) {
        BankAccount a = from.id <= to.id ? from : to;
        BankAccount b = from.id <= to.id ? to   : from;

        synchronized (a) {
            synchronized (b) {
                from.withdraw(amount);
                to.deposit(amount);
            }
        }
    }

    /** Небезопасный перевод — только для сравнения производительности (возможны race!). */
    public static void transferUnsafe(BankAccount from, BankAccount to, long amount) {
        // Без синхронизации — может нарушить инварианты при конкурентном доступе
        from.balance -= amount;
        to.balance   += amount;
    }

    /** Проверка целостности суммарного баланса среди всех аккаунтов. */
    public static long total(BankAccount[] accs) {
        long s = 0;
        for (BankAccount a : accs) s += a.getBalance();
        return s;
    }
}
