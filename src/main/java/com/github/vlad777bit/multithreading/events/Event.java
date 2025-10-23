package com.github.vlad777bit.multithreading.events;

import java.time.Instant;
import java.util.UUID;

public record Event(
        String id,          // уникальный id события
        String topic,       // тема/канал
        String payload,     // произвольные данные
        Instant ts          // метка времени
) {
    public static Event of(String topic, String payload) {
        return new Event(UUID.randomUUID().toString(), topic, payload, Instant.now());
    }
}