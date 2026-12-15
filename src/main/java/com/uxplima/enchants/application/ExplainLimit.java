package com.uxplima.enchants.application;

import java.util.Objects;
import java.util.UUID;
import java.util.function.IntSupplier;

import com.uxplima.enchants.application.port.LimitPermissions;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.limit.LimitCalculation;

public final class ExplainLimit {

    private final LimitPermissions permissions;
    private final IntSupplier base;

    public ExplainLimit(LimitPermissions permissions, IntSupplier base) {
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.base = Objects.requireNonNull(base, "base");
    }

    public LimitCalculation run(UUID player, EnchantmentSet current) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(current, "current");
        return new LimitCalculation(
                Math.max(0, base.getAsInt()),
                Math.max(0, permissions.grantedLimit(player)),
                permissions.node(player),
                current.size());
    }
}
