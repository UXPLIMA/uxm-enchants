package com.uxplima.enchants.adapter.outbound.content;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.uxplima.enchants.domain.LocalisedText;

final class Names {

    private Names() {}

    static LocalisedText read(ContentFile file, String path, String fallback) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(fallback, "fallback");
        if (!file.has(path)) {
            return LocalisedText.of(fallback);
        }
        Map<Locale, String> byLanguage = file.byLanguage(path);
        if (byLanguage.isEmpty()) {
            String written = file.string(path);
            return ContentLines.named(written).orElseGet(() -> LocalisedText.of(written));
        }
        return new LocalisedText(byLanguage, first(byLanguage, fallback));
    }

    private static String first(Map<Locale, String> byLanguage, String fallback) {
        for (String value : byLanguage.values()) {
            return value;
        }
        return fallback;
    }
}
