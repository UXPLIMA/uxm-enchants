package com.uxplima.enchants.domain;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record Target(String id, LocalisedText name, Set<String> materials, Set<SlotGroup> slots) {

    public Target {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(materials, "materials");
        Objects.requireNonNull(slots, "slots");
        id = id.trim().toLowerCase(Locale.ROOT);
        if (id.isEmpty()) {
            throw new IllegalArgumentException("a target must be named");
        }
        Set<String> upper = new LinkedHashSet<>();
        for (String material : materials) {
            upper.add(material.trim().toUpperCase(Locale.ROOT));
        }
        materials = Set.copyOf(upper);
        slots = Set.copyOf(new LinkedHashSet<>(slots));
        if (slots.isEmpty()) {
            throw new IllegalArgumentException("target '" + id + "' names no equipment slot");
        }
    }

    public static Target of(String id, List<String> materials, SlotGroup slot) {
        return new Target(id, LocalisedText.of(id), Set.copyOf(materials), Set.of(slot));
    }

    public boolean accepts(String material) {
        Objects.requireNonNull(material, "material");
        return materials.contains(material.trim().toUpperCase(Locale.ROOT));
    }

    public boolean firesIn(SlotGroup slot) {
        Objects.requireNonNull(slot, "slot");
        for (SlotGroup group : slots) {
            if (group.covers(slot)) {
                return true;
            }
        }
        return false;
    }
}
