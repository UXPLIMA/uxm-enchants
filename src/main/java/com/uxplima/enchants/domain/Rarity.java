package com.uxplima.enchants.domain;

import java.util.Locale;
import java.util.Objects;

public record Rarity(
        String id,
        LocalisedText name,
        Modifier tableChance,
        int minimumLevel,
        Modifier villagerChance,
        Modifier lootChance,
        int order,
        Modifier fishingChance,
        Modifier mobDropChance,
        Modifier raidChance) {

    public Rarity(
            String id,
            LocalisedText name,
            Modifier tableChance,
            int minimumLevel,
            Modifier villagerChance,
            Modifier lootChance,
            int order) {
        this(
                id,
                name,
                tableChance,
                minimumLevel,
                villagerChance,
                lootChance,
                order,
                lootChance,
                lootChance,
                lootChance);
    }

    public Rarity {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(tableChance, "tableChance");
        Objects.requireNonNull(villagerChance, "villagerChance");
        Objects.requireNonNull(lootChance, "lootChance");
        Objects.requireNonNull(fishingChance, "fishingChance");
        Objects.requireNonNull(mobDropChance, "mobDropChance");
        Objects.requireNonNull(raidChance, "raidChance");
        Objects.requireNonNull(id, "id");
        id = id.trim().toLowerCase(Locale.ROOT);
        if (id.isEmpty()) {
            throw new IllegalArgumentException("a rarity must be named");
        }
        if (minimumLevel < 1) {
            throw new IllegalArgumentException("rarity '" + id + "' has a minimum-level below 1: " + minimumLevel);
        }
    }

    public double chancePercent(AcquisitionRoute route, int level) {
        Objects.requireNonNull(route, "route");
        return switch (route) {
            case TABLE -> tableChance.valueAt(level);
            case VILLAGER -> villagerChance.valueAt(level);
            case LOOT -> lootChance.valueAt(level);
            case FISHING -> fishingChance.valueAt(level);
            case MOB_DROP -> mobDropChance.valueAt(level);
            case RAID -> raidChance.valueAt(level);
            case ANVIL -> 0.0;
        };
    }
}
