package com.uxplima.enchants.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.event.EnchantmentEvent;

public final class RemoveEnchantment {

    public Optional<EnchantmentEvent.Removed> run(EnchantmentSet current, EnchantmentId id) {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(id, "id");
        if (!current.has(id)) {
            return Optional.empty();
        }
        return Optional.of(new EnchantmentEvent.Removed(id, current.without(id)));
    }
}
