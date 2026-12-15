package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.Objects;

public record EnchantType(
        String id, LocalisedText name, String format, int limitPerItem, boolean grindstoneRemovable, int order) {

    public static final int NO_LIMIT = Integer.MAX_VALUE;

    public EnchantType {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(format, "format");
        Objects.requireNonNull(id, "id");
        id = id.trim().toLowerCase(Locale.ROOT);
        if (id.isEmpty()) {
            throw new IllegalArgumentException("a type must be named");
        }
        if (limitPerItem < 1) {
            throw new IllegalArgumentException("type '" + id + "' has a limit-per-item below 1: " + limitPerItem);
        }
    }

    public boolean limited() {
        return limitPerItem != NO_LIMIT;
    }
}
