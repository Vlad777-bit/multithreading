package com.github.vlad777bit.multithreading.blockingq;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TitleExtractor {
    private static final Pattern TITLE = Pattern.compile("(?is)<title>(.*?)</title>");

    public static String extract(String html) {
        if (html == null) return "(no-content)";
        Matcher m = TITLE.matcher(html);
        return m.find() ? m.group(1).trim().replaceAll("\\s+", " ") : "(no-title)";
    }
}
