package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public record VanillaDisplay(String key, LocalisedText name, LocalisedText description, Optional<String> typeId) {

    public VanillaDisplay {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(typeId, "typeId");
        if (key.isBlank()) {
            throw new IllegalArgumentException("a vanilla enchantment names a key, and this one is blank");
        }
        key = normalise(key);
    }

    public static VanillaDisplay ofKey(String key) {
        String normalised = normalise(key);
        return new VanillaDisplay(
                normalised, LocalisedText.of(titleCase(normalised)), LocalisedText.of(""), Optional.empty());
    }

    public static String normalise(String key) {
        Objects.requireNonNull(key, "key");
        String trimmed = key.strip().toLowerCase(Locale.ROOT);
        int colon = trimmed.indexOf(':');
        return colon < 0 ? trimmed : trimmed.substring(colon + 1);
    }

    private static String titleCase(String key) {
        StringBuilder words = new StringBuilder(key.length());
        boolean start = true;
        for (int at = 0; at < key.length(); at++) {
            char letter = key.charAt(at);
            if (letter == '_' || letter == '.') {
                words.append(' ');
                start = true;
                continue;
            }
            words.append(start ? Character.toUpperCase(letter) : letter);
            start = false;
        }
        return words.toString();
    }
}
