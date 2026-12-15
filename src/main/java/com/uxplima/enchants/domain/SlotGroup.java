package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public enum SlotGroup {
    MAINHAND("mainhand"),
    OFFHAND("offhand"),
    HANDS("hands"),
    HELMET("helmet"),
    CHESTPLATE("chestplate"),
    LEGGINGS("leggings"),
    BOOTS("boots"),
    ARMOR("armor"),
    ANY("any");

    private final String id;

    SlotGroup(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<SlotGroup> byId(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = value.trim().toLowerCase(Locale.ROOT);
        for (SlotGroup group : values()) {
            if (group.id.equals(wanted)) {
                return Optional.of(group);
            }
        }
        return Optional.empty();
    }

    public boolean covers(SlotGroup slot) {
        if (this == ANY || this == slot) {
            return true;
        }
        return switch (this) {
            case HANDS -> slot == MAINHAND || slot == OFFHAND;
            case ARMOR -> ARMOUR_SLOTS.contains(slot);
            default -> false;
        };
    }

    private static final Set<SlotGroup> ARMOUR_SLOTS = Set.of(HELMET, CHESTPLATE, LEGGINGS, BOOTS);
}
