package com.github.vlad777bit.multithreading.blockingq;

import java.net.URI;

public record UrlTask(URI uri) {
    public static final UrlTask POISON = new UrlTask(URI.create("poison://exit"));
    public boolean isPoison() { return this == POISON; }
}
