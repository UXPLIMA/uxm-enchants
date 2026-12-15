package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public record LocalisedText(Map<Locale, String> values, String fallback) {

    public LocalisedText {
        Objects.requireNonNull(values, "values");
        Objects.requireNonNull(fallback, "fallback");
        values = Map.copyOf(values);
    }

    public static LocalisedText of(String value) {
        return new LocalisedText(Map.of(), value);
    }

    public String in(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        String exact = values.get(locale);
        if (exact != null) {
            return exact;
        }
        for (Map.Entry<Locale, String> entry : values.entrySet()) {
            if (entry.getKey().getLanguage().equals(locale.getLanguage())) {
                return entry.getValue();
            }
        }
        return fallback;
    }

    public boolean has(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        if (values.containsKey(locale)) {
            return true;
        }
        return values.keySet().stream().anyMatch(known -> known.getLanguage().equals(locale.getLanguage()));
    }
}
