package com.uxplima.enchants.domain.limit;

import java.util.Objects;

public record LimitCalculation(int base, int granted, String node, int used) {

    public LimitCalculation {
        Objects.requireNonNull(node, "node");
        if (base < 0) {
            throw new IllegalArgumentException("a base limit is not negative, got: " + base);
        }
        if (granted < 0) {
            throw new IllegalArgumentException("a granted limit is not negative, got: " + granted);
        }
        if (used < 0) {
            throw new IllegalArgumentException("a used count is not negative, got: " + used);
        }
    }

    public int total() {
        return Math.max(base, granted);
    }

    public int remaining() {
        return Math.max(0, total() - used);
    }

    public boolean hasRoom() {
        return remaining() > 0;
    }

    public boolean raisedByNode() {
        return granted > base;
    }
}
