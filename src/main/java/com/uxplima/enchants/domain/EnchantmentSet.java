package com.uxplima.enchants.domain;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public record EnchantmentSet(Map<EnchantmentId, Integer> levels) {

    private static final EnchantmentSet EMPTY = new EnchantmentSet(Map.of());

    public EnchantmentSet {
        Objects.requireNonNull(levels, "levels");
        Map<EnchantmentId, Integer> sorted = new TreeMap<>(Comparator.comparing(EnchantmentId::value));
        for (Map.Entry<EnchantmentId, Integer> entry : levels.entrySet()) {
            if (entry.getValue() == null || entry.getValue() < 1) {
                throw new IllegalArgumentException(
                        "a level starts at 1, and '" + entry.getKey() + "' has " + entry.getValue());
            }
            sorted.put(entry.getKey(), entry.getValue());
        }
        levels = Map.copyOf(sorted);
    }

    public static EnchantmentSet empty() {
        return EMPTY;
    }

    public Optional<Integer> level(EnchantmentId id) {
        return Optional.ofNullable(levels.get(id));
    }

    public boolean has(EnchantmentId id) {
        return levels.containsKey(id);
    }

    public int size() {
        return levels.size();
    }

    public boolean isEmpty() {
        return levels.isEmpty();
    }

    public List<EnchantmentId> ids() {
        return List.copyOf(levels.keySet());
    }

    public EnchantmentSet with(EnchantmentId id, int level) {
        Objects.requireNonNull(id, "id");
        Map<EnchantmentId, Integer> next = new LinkedHashMap<>(levels);
        next.put(id, level);
        return new EnchantmentSet(next);
    }

    public EnchantmentSet without(EnchantmentId id) {
        Objects.requireNonNull(id, "id");
        if (!levels.containsKey(id)) {
            return this;
        }
        Map<EnchantmentId, Integer> next = new LinkedHashMap<>(levels);
        next.remove(id);
        return new EnchantmentSet(next);
    }

    public EnchantmentSet withoutAll(Iterable<EnchantmentId> ids) {
        EnchantmentSet result = this;
        for (EnchantmentId id : ids) {
            result = result.without(id);
        }
        return result;
    }
}
