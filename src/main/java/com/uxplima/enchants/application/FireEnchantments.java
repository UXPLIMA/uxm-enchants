package com.uxplima.enchants.application;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.application.port.EnchantPermissions;
import com.uxplima.enchants.application.port.PlayerPreferences;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.SlotGroup;
import com.uxplima.enchants.domain.Target;
import com.uxplima.enchants.domain.effect.EffectDefinition;
import com.uxplima.enchants.domain.effect.Trigger;

public final class FireEnchantments {

    private final ContentSource content;
    private final EnchantPermissions permissions;
    private final PlayerPreferences preferences;

    public FireEnchantments(ContentSource content, EnchantPermissions permissions, PlayerPreferences preferences) {
        this.content = Objects.requireNonNull(content, "content");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    public List<Planned> plan(
            UUID player,
            SlotGroup slot,
            Trigger trigger,
            EnchantmentSet onItem,
            Predicate<String> worldAllows,
            String world,
            RandomGenerator random,
            Instant now) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(trigger, "trigger");
        Objects.requireNonNull(onItem, "onItem");
        Objects.requireNonNull(worldAllows, "worldAllows");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(random, "random");
        Objects.requireNonNull(now, "now");

        if (!worldAllows.test(world)) {
            return List.of();
        }

        Catalogue catalogue = content.catalogue();
        List<Planned> planned = new ArrayList<>();
        for (EnchantmentId id : onItem.ids()) {
            CustomEnchantment enchantment = catalogue.enchantment(id).orElse(null);
            if (enchantment == null || enchantment.trigger() != trigger) {
                continue;
            }
            if (!firesIn(catalogue, enchantment, slot)) {
                continue;
            }
            if (!permissions.mayUse(player, enchantment)) {
                continue;
            }
            int level = onItem.level(id).orElseThrow();
            for (EffectDefinition effect : enchantment.effects()) {
                if (!chancePasses(effect, level, random)) {
                    continue;
                }
                if (onCooldown(player, id, now)) {
                    continue;
                }
                startCooldown(player, id, effect, level, now);
                planned.add(new Planned(enchantment, level, effect));
            }
        }
        return List.copyOf(planned);
    }

    private static boolean firesIn(Catalogue catalogue, CustomEnchantment enchantment, SlotGroup slot) {
        for (String targetId : enchantment.targetIds()) {
            Optional<Target> target = catalogue.target(targetId);
            if (target.isPresent() && target.get().firesIn(slot)) {
                return true;
            }
        }
        return false;
    }

    private static boolean chancePasses(EffectDefinition effect, int level, RandomGenerator random) {
        double chance = effect.chancePercent().valueAt(level);
        return chance >= 100.0 || random.nextDouble() * 100.0 < chance;
    }

    private boolean onCooldown(UUID player, EnchantmentId id, Instant now) {
        return preferences.cooldownUntil(player, id).filter(now::isBefore).isPresent();
    }

    private void startCooldown(UUID player, EnchantmentId id, EffectDefinition effect, int level, Instant now) {
        double seconds = effect.cooldownSeconds().valueAt(level);
        if (seconds <= 0.0) {
            return;
        }
        preferences.setCooldown(player, id, now.plus(Duration.ofMillis((long) (seconds * 1000.0))));
    }

    public record Planned(CustomEnchantment enchantment, int level, EffectDefinition effect) {

        public Planned {
            Objects.requireNonNull(enchantment, "enchantment");
            Objects.requireNonNull(effect, "effect");
        }

        public Duration delay() {
            double seconds = effect.delaySeconds().valueAt(level);
            return seconds <= 0.0 ? Duration.ZERO : Duration.ofMillis((long) (seconds * 1000.0));
        }
    }
}
