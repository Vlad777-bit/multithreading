package com.github.vlad777bit.multithreading.collector;

import java.util.Objects;

public class Item {
    private final String key;
    private final int value;

    public Item(String key, int value) {
        this.key = key;
        this.value = value;
    }

    public String key() {
        return key;
    }
    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Item)) {
            return false;
        }

        Item item = (Item) o;
        return value == item.value && Objects.equals(key, item.key);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, value);
    }

    @Override
    public String toString() {
        return "Item{key='" + key + "', value=" + value + '}';
    }
}
