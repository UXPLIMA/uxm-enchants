package com.uxplima.enchants.application;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.application.port.EnchantPermissions;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentRules;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.event.EnchantmentEvent;
import com.uxplima.enchants.domain.limit.LimitCalculation;

public final class ApplyEnchantment {

    private final ContentSource content;
    private final EnchantPermissions permissions;
    private final ExplainLimit limits;
    private final java.util.function.BooleanSupplier overpoweringOn;

    public ApplyEnchantment(ContentSource content, EnchantPermissions permissions, ExplainLimit limits) {
        this(content, permissions, limits, () -> false);
    }

    public ApplyEnchantment(
            ContentSource content,
            EnchantPermissions permissions,
            ExplainLimit limits,
            java.util.function.BooleanSupplier overpoweringOn) {
        this.overpoweringOn = Objects.requireNonNull(overpoweringOn, "overpoweringOn");
        this.content = Objects.requireNonNull(content, "content");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.limits = Objects.requireNonNull(limits, "limits");
    }

    public Result run(
            UUID player, String material, EnchantmentSet current, EnchantmentId id, int level, AcquisitionRoute via) {
        return run(player, material, current, id, level, via, Set.of());
    }

    public Result run(
            UUID player,
            String material,
            EnchantmentSet current,
            EnchantmentId id,
            int level,
            AcquisitionRoute via,
            Set<String> foreign) {
        Objects.requireNonNull(foreign, "foreign");
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(via, "via");

        CustomEnchantment enchantment = content.catalogue().enchantment(id).orElse(null);
        if (enchantment == null) {
            return new Result.Unknown(id);
        }
        if (asksPermission(via) && !permissions.mayUse(player, enchantment)) {
            return new Result.NotPermitted(enchantment);
        }
        if (!fits(enchantment, material, via)) {
            return new Result.WrongItem(enchantment, material);
        }

        LimitCalculation limit = limits.run(player, current);
        boolean overpowering = via == AcquisitionRoute.ANVIL && overpoweringOn.getAsBoolean();
        EnchantmentRules.Decision decision = new EnchantmentRules(content.catalogue())
                .decide(current, enchantment, level, limit, overpowering, foreign);
        if (decision instanceof EnchantmentRules.Decision.Allowed allowed) {
            return new Result.Applied(
                    enchantment, new EnchantmentEvent.Applied(id, level, allowed.result(), allowed.removed(), via));
        }
        return new Result.Refused(enchantment, decision);
    }

    private static boolean asksPermission(AcquisitionRoute via) {
        return via == AcquisitionRoute.TABLE || via == AcquisitionRoute.ANVIL;
    }

    private static boolean fits(CustomEnchantment enchantment, String material, AcquisitionRoute via) {
        return via == AcquisitionRoute.TABLE ? enchantment.tableOffers(material) : enchantment.anvilAccepts(material);
    }

    public sealed interface Result {

        record Applied(CustomEnchantment enchantment, EnchantmentEvent.Applied event) implements Result {}

        record Unknown(EnchantmentId id) implements Result {}

        record NotPermitted(CustomEnchantment enchantment) implements Result {}

        record WrongItem(CustomEnchantment enchantment, String material) implements Result {}

        record Refused(CustomEnchantment enchantment, EnchantmentRules.Decision decision) implements Result {}
    }
}
