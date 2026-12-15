package com.uxplima.enchants.adapter.outbound.content;

import java.util.Objects;

public final class ContentException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String file;
    private final int line;
    private final String key;

    public ContentException(String file, int line, String key, String reason) {
        super(describe(file, line, key, reason));
        this.file = Objects.requireNonNull(file, "file");
        this.line = line;
        this.key = Objects.requireNonNull(key, "key");
    }

    public ContentException(String file, int line, String key, String reason, Throwable cause) {
        super(describe(file, line, key, reason), cause);
        this.file = Objects.requireNonNull(file, "file");
        this.line = line;
        this.key = Objects.requireNonNull(key, "key");
    }

    private static String describe(String file, int line, String key, String reason) {
        StringBuilder message = new StringBuilder(file);
        if (line > 0) {
            message.append(':').append(line);
        }
        if (!key.isEmpty()) {
            message.append(" [").append(key).append(']');
        }
        return message.append(' ').append(reason).toString();
    }

    public String file() {
        return file;
    }

    public int line() {
        return line;
    }

    public String key() {
        return key;
    }
}
