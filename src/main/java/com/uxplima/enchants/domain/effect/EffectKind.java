package com.uxplima.enchants.domain.effect;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record EffectKind(String id, EffectScope scope, Set<String> requiredArguments) {

    public EffectKind {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(requiredArguments, "requiredArguments");
        id = id.trim().toLowerCase(Locale.ROOT);
        if (id.isEmpty()) {
            throw new IllegalArgumentException("an effect must be named");
        }
        if (scope == null) {
            throw new IllegalArgumentException("effect '" + id + "' declares nothing about what it touches");
        }
        requiredArguments = Set.copyOf(new LinkedHashSet<>(requiredArguments));
    }

    public static EffectKind of(String id, EffectScope scope, String... requiredArguments) {
        return new EffectKind(id, scope, Set.of(requiredArguments));
    }
}
