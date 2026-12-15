package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.regex.Pattern;

public record EnchantmentId(String value) implements Comparable<EnchantmentId> {

    private static final Pattern SHAPE = Pattern.compile("[a-z0-9]([a-z0-9-]{0,62}[a-z0-9])?");

    public EnchantmentId {
        if (value == null) {
            throw new IllegalArgumentException("an enchantment id must not be null");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!SHAPE.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "an enchantment id holds lower-case letters, digits and hyphens only, got: " + value);
        }
    }

    public static EnchantmentId of(String value) {
        return new EnchantmentId(value);
    }

    @Override
    public int compareTo(EnchantmentId other) {
        return value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value;
    }
}
