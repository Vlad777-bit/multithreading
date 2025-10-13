package com.github.vlad777bit.multithreading.httpbench;

import java.net.URI;

public final class HttpBenchResult {
    public final URI uri;
    public final int status;
    public final long durationMs;
    public final String error;

    public HttpBenchResult(URI uri, int status, long durationMs, String error) {
        this.uri = uri;
        this.status = status;
        this.durationMs = durationMs;
        this.error = error;
    }

    public boolean ok() { return error == null && status >= 200 && status < 400; }

    @Override
    public String toString() {
        return String.format("%s -> status=%s, time=%d ms%s",
                uri, (error == null ? status : "ERR"),
                durationMs, (error == null ? "" : " (" + error + ")"));
    }
}
