package com.github.vlad777bit.multithreading.cf.model;

public record FinalResult(
        String id,
        String title,
        double priceLocal,
        String currency,
        String notes,        // сюда пишем, если был частичный результат/ошибка
        boolean ok
) { }
