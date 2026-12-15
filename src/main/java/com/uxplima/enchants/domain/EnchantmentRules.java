package com.uxplima.enchants.domain;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.uxplima.enchants.domain.limit.LimitCalculation;

public final class EnchantmentRules {

    private final Catalogue catalogue;

    public EnchantmentRules(Catalogue catalogue) {
        this.catalogue = Objects.requireNonNull(catalogue, "catalogue");
    }

    public Decision decide(EnchantmentSet current, CustomEnchantment enchantment, int level, LimitCalculation limit) {
        return decide(current, enchantment, level, limit, false);
    }

    public Decision decide(
            EnchantmentSet current,
            CustomEnchantment enchantment,
            int level,
            LimitCalculation limit,
            boolean overpowering) {
        return decide(current, enchantment, level, limit, overpowering, java.util.Set.of());
    }

    public Decision decide(
            EnchantmentSet current,
            CustomEnchantment enchantment,
            int level,
            LimitCalculation limit,
            boolean overpowering,
            java.util.Set<String> foreign) {
        Objects.requireNonNull(foreign, "foreign");
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(enchantment, "enchantment");
        Objects.requireNonNull(limit, "limit");

        int ceiling = enchantment.ceiling(overpowering);
        if (level < 1 || level > ceiling) {
            return new Decision.OverMaximumLevel(ceiling);
        }

        Optional<EnchantmentId> conflict = firstOf(enchantment.conflicts(), current);
        if (conflict.isPresent()) {
            return new Decision.Conflicts(conflict.get());
        }
        for (String other : enchantment.foreignConflicts()) {
            if (foreign.contains(other)) {
                return new Decision.ConflictsElsewhere(other);
            }
        }
        for (EnchantmentId other : current.ids()) {
            Optional<CustomEnchantment> held = catalogue.enchantment(other);
            if (held.isEmpty()) {
                continue;
            }
            if (held.get().conflicts().contains(enchantment.id()) || enchantment.excludes(held.get())) {
                return new Decision.Conflicts(other);
            }
        }

        for (EnchantmentId needed : enchantment.required()) {
            if (!current.has(needed)) {
                return new Decision.MissingRequirement(needed);
            }
        }

        EnchantmentSet after = current.withoutAll(enchantment.removed()).with(enchantment.id(), level);

        if (after.size() > current.size() && !limit.hasRoom()) {
            return new Decision.LimitReached(limit);
        }

        Optional<EnchantType> type = catalogue.typeOf(enchantment);
        if (type.isPresent() && type.get().limited()) {
            int ofType = countOfType(after, type.get().id());
            if (ofType > type.get().limitPerItem()) {
                return new Decision.TypeLimitReached(type.get());
            }
        }

        return new Decision.Allowed(after, Set.copyOf(removedFrom(current, enchantment)));
    }

    public int countOfType(EnchantmentSet set, String typeId) {
        Objects.requireNonNull(set, "set");
        int count = 0;
        for (EnchantmentId id : set.ids()) {
            Optional<CustomEnchantment> enchantment = catalogue.enchantment(id);
            if (enchantment.isPresent() && enchantment.get().typeId().equals(typeId)) {
                count++;
            }
        }
        return count;
    }

    public int countOfRarity(EnchantmentSet set, String rarityId) {
        Objects.requireNonNull(set, "set");
        int count = 0;
        for (EnchantmentId id : set.ids()) {
            Optional<CustomEnchantment> enchantment = catalogue.enchantment(id);
            if (enchantment.isPresent() && enchantment.get().rarityId().equals(rarityId)) {
                count++;
            }
        }
        return count;
    }

    public boolean grindstoneMayRemove(EnchantmentId id) {
        return catalogue
                .enchantment(id)
                .flatMap(catalogue::typeOf)
                .map(EnchantType::grindstoneRemovable)
                .orElse(false);
    }

    private Set<EnchantmentId> removedFrom(EnchantmentSet current, CustomEnchantment enchantment) {
        Set<EnchantmentId> gone = new LinkedHashSet<>();
        for (EnchantmentId id : enchantment.removed()) {
            if (current.has(id)) {
                gone.add(id);
            }
        }
        return gone;
    }

    private static Optional<EnchantmentId> firstOf(Set<EnchantmentId> wanted, EnchantmentSet current) {
        for (EnchantmentId id : wanted) {
            if (current.has(id)) {
                return Optional.of(id);
            }
        }
        return Optional.empty();
    }

    public sealed interface Decision {

        record Allowed(EnchantmentSet result, Set<EnchantmentId> removed) implements Decision {}

        record Conflicts(EnchantmentId other) implements Decision {}

        record ConflictsElsewhere(String other) implements Decision {}

        record MissingRequirement(EnchantmentId needed) implements Decision {}

        record OverMaximumLevel(int maximum) implements Decision {}

        record LimitReached(LimitCalculation limit) implements Decision {}

        record TypeLimitReached(EnchantType type) implements Decision {}
    }
}
