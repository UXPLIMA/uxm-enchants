package com.uxplima.enchants.adapter.inbound;

import java.util.Locale;
import java.util.Objects;

public final class ItemNames {

    private static final char UNDERSCORE = '_';

    private static final char SPACE = ' ';

    private ItemNames() {}

    public static String of(String material) {
        Objects.requireNonNull(material, "material");
        String trimmed = material.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        StringBuilder words = new StringBuilder(trimmed.length());
        boolean opening = true;
        for (int at = 0; at < trimmed.length(); at++) {
            char letter = trimmed.charAt(at);
            if (letter == UNDERSCORE) {
                words.append(SPACE);
                opening = true;
                continue;
            }
            words.append(opening ? Character.toUpperCase(letter) : Character.toLowerCase(letter));
            opening = false;
        }
        return words.toString();
    }

    public static String of(org.bukkit.Material material) {
        Objects.requireNonNull(material, "material");
        return of(material.name().toUpperCase(Locale.ROOT));
    }
}
