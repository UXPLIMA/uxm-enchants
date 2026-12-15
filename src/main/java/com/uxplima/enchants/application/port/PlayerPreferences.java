package com.uxplima.enchants.application.port;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.enchants.domain.EnchantmentId;

public interface PlayerPreferences {

    boolean descriptionsOn(UUID player);

    void setDescriptions(UUID player, boolean on);

    Optional<Instant> cooldownUntil(UUID player, EnchantmentId enchantment);

    void setCooldown(UUID player, EnchantmentId enchantment, Instant until);
}
