package com.uxplima.enchants.adapter.outbound.effect;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.effect.EffectDefinition;
import org.jspecify.annotations.Nullable;

public record EffectContext(
        Player player,
        @Nullable LivingEntity victim,
        @Nullable Block block,
        @Nullable BlockState broken,
        ItemStack item,
        CustomEnchantment enchantment,
        int level,
        EffectDefinition effect) {

    public EffectContext {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(enchantment, "enchantment");
        Objects.requireNonNull(effect, "effect");
        if (level < 1) {
            throw new IllegalArgumentException("a level starts at 1, got: " + level);
        }
    }

    public Optional<LivingEntity> hit() {
        return Optional.ofNullable(victim);
    }

    public Optional<BlockState> brokenState() {
        return Optional.ofNullable(broken);
    }

    public Optional<Block> touched() {
        return Optional.ofNullable(block);
    }

    public Location where() {
        if (block != null) {
            return block.getLocation();
        }
        return victim == null ? at(player) : at(victim);
    }

    public Location aimedAt() {
        return at(aim());
    }

    private static Location at(LivingEntity entity) {
        return Objects.requireNonNull(entity.getLocation(), "location");
    }

    public LivingEntity aim() {
        if (effect.text("target").map("self"::equalsIgnoreCase).orElse(false)) {
            return player;
        }
        return victim == null ? player : victim;
    }

    public double number(String name, double fallback) {
        Objects.requireNonNull(name, "name");
        return effect.number(name, level).orElse(fallback);
    }

    public int whole(String name, int fallback) {
        Objects.requireNonNull(name, "name");
        return effect.whole(name, level, fallback);
    }
}
