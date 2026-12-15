package com.uxplima.enchants.domain;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.uxplima.enchants.domain.effect.EffectDefinition;
import com.uxplima.enchants.domain.effect.Trigger;

public record CustomEnchantment(
        EnchantmentId id,
        LocalisedText name,
        LocalisedText description,
        String rarityId,
        String typeId,
        List<String> targetIds,
        Set<String> anvilItems,
        Set<String> tableItems,
        int maximumLevel,
        Set<EnchantmentId> conflicts,
        Set<String> foreignConflicts,
        Set<EnchantmentId> required,
        Set<EnchantmentId> removed,
        String permission,
        Trigger trigger,
        List<EffectDefinition> effects,
        Map<String, String> numbers,
        Set<AcquisitionRoute> routes,
        int overpoweredMaximum,
        Set<String> exclusiveGroups) {

    public CustomEnchantment(
            EnchantmentId id,
            LocalisedText name,
            LocalisedText description,
            String rarityId,
            String typeId,
            List<String> targetIds,
            Set<String> anvilItems,
            Set<String> tableItems,
            int maximumLevel,
            Set<EnchantmentId> conflicts,
            Set<EnchantmentId> required,
            Set<EnchantmentId> removed,
            String permission,
            Trigger trigger,
            List<EffectDefinition> effects,
            Map<String, String> numbers,
            Set<AcquisitionRoute> routes,
            int overpoweredMaximum,
            Set<String> exclusiveGroups) {
        this(
                id,
                name,
                description,
                rarityId,
                typeId,
                targetIds,
                anvilItems,
                tableItems,
                maximumLevel,
                conflicts,
                Set.of(),
                required,
                removed,
                permission,
                trigger,
                effects,
                numbers,
                routes,
                overpoweredMaximum,
                exclusiveGroups);
    }

    public CustomEnchantment(
            EnchantmentId id,
            LocalisedText name,
            LocalisedText description,
            String rarityId,
            String typeId,
            List<String> targetIds,
            Set<String> anvilItems,
            Set<String> tableItems,
            int maximumLevel,
            Set<EnchantmentId> conflicts,
            Set<EnchantmentId> required,
            Set<EnchantmentId> removed,
            String permission,
            Trigger trigger,
            List<EffectDefinition> effects,
            Map<String, String> numbers,
            Set<AcquisitionRoute> routes) {
        this(
                id,
                name,
                description,
                rarityId,
                typeId,
                targetIds,
                anvilItems,
                tableItems,
                maximumLevel,
                conflicts,
                required,
                removed,
                permission,
                trigger,
                effects,
                numbers,
                routes,
                maximumLevel,
                Set.of());
    }

    public CustomEnchantment(
            EnchantmentId id,
            LocalisedText name,
            LocalisedText description,
            String rarityId,
            String typeId,
            List<String> targetIds,
            Set<String> anvilItems,
            Set<String> tableItems,
            int maximumLevel,
            Set<EnchantmentId> conflicts,
            Set<EnchantmentId> required,
            Set<EnchantmentId> removed,
            String permission,
            Trigger trigger,
            List<EffectDefinition> effects,
            boolean tableEnabled,
            boolean villagerEnabled,
            boolean lootEnabled,
            boolean anvilEnabled) {
        this(
                id,
                name,
                description,
                rarityId,
                typeId,
                targetIds,
                anvilItems,
                tableItems,
                maximumLevel,
                conflicts,
                required,
                removed,
                permission,
                trigger,
                effects,
                Map.of(),
                routesOf(tableEnabled, villagerEnabled, lootEnabled, anvilEnabled));
    }

    public CustomEnchantment {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(rarityId, "rarityId");
        Objects.requireNonNull(typeId, "typeId");
        Objects.requireNonNull(permission, "permission");
        foreignConflicts = Set.copyOf(Objects.requireNonNull(foreignConflicts, "foreignConflicts"));
        Objects.requireNonNull(trigger, "trigger");
        exclusiveGroups = Set.copyOf(exclusiveGroups);
        targetIds = List.copyOf(targetIds);
        anvilItems = upper(anvilItems);
        tableItems = upper(tableItems);
        conflicts = Set.copyOf(conflicts);
        required = Set.copyOf(required);
        removed = Set.copyOf(removed);
        effects = List.copyOf(effects);
        routes = Set.copyOf(routes);
        numbers = Map.copyOf(numbers);
        if (maximumLevel < 1) {
            maximumLevel = UNCAPPED;
        }
        if (conflicts.contains(id) || required.contains(id) || removed.contains(id)) {
            throw new IllegalArgumentException("enchantment '" + id + "' names itself in a combine list");
        }
    }

    private static Set<String> upper(Set<String> values) {
        Set<String> out = new LinkedHashSet<>();
        for (String value : values) {
            out.add(value.trim().toUpperCase(java.util.Locale.ROOT));
        }
        return Set.copyOf(out);
    }

    public boolean anvilAccepts(String material) {
        return anvilItems.contains(material.trim().toUpperCase(java.util.Locale.ROOT));
    }

    public boolean tableOffers(String material) {
        return tableItems.contains(material.trim().toUpperCase(java.util.Locale.ROOT));
    }

    public boolean reachableThrough(AcquisitionRoute route) {
        return routes.contains(route);
    }

    public static final int UNCAPPED = Integer.MAX_VALUE;

    public boolean uncapped() {
        return maximumLevel >= UNCAPPED;
    }

    public int clampLevel(int level) {
        return Math.max(1, Math.min(level, maximumLevel));
    }

    public int ceiling(boolean overpowering) {
        return overpowering ? Math.max(maximumLevel, overpoweredMaximum) : maximumLevel;
    }

    public boolean overpowerable() {
        return overpoweredMaximum > maximumLevel;
    }

    public Map<String, Double> effectNumbersAt(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("a level starts at 1, got: " + level);
        }
        Map<String, Double> found = new java.util.LinkedHashMap<>();
        found.put("level", (double) level);
        for (EffectDefinition effect : effects) {
            for (Map.Entry<String, com.uxplima.enchants.domain.effect.Argument> argument :
                    effect.arguments().entrySet()) {
                if (argument.getValue() instanceof com.uxplima.enchants.domain.effect.Argument.Numeric numeric) {
                    found.putIfAbsent(argument.getKey(), numeric.value().valueAt(level));
                }
            }
            found.putIfAbsent("chance", effect.chancePercent().valueAt(level));
            found.putIfAbsent("cooldown", effect.cooldownSeconds().valueAt(level));
            found.putIfAbsent("delay", effect.delaySeconds().valueAt(level));
        }
        return Map.copyOf(found);
    }

    private static Set<AcquisitionRoute> routesOf(boolean table, boolean villager, boolean loot, boolean anvil) {
        Set<AcquisitionRoute> routes = new LinkedHashSet<>();
        if (table) {
            routes.add(AcquisitionRoute.TABLE);
        }
        if (villager) {
            routes.add(AcquisitionRoute.VILLAGER);
        }
        if (loot) {
            routes.add(AcquisitionRoute.LOOT);
        }
        if (anvil) {
            routes.add(AcquisitionRoute.ANVIL);
        }
        return routes;
    }

    public boolean tableEnabled() {
        return reachableThrough(AcquisitionRoute.TABLE);
    }

    public boolean villagerEnabled() {
        return reachableThrough(AcquisitionRoute.VILLAGER);
    }

    public boolean lootEnabled() {
        return reachableThrough(AcquisitionRoute.LOOT);
    }

    public boolean anvilEnabled() {
        return reachableThrough(AcquisitionRoute.ANVIL);
    }

    public boolean excludes(CustomEnchantment other) {
        Objects.requireNonNull(other, "other");
        if (other.id().equals(id)) {
            return false;
        }
        for (String group : exclusiveGroups) {
            if (other.exclusiveGroups().contains(group)) {
                return true;
            }
        }
        return false;
    }
}
