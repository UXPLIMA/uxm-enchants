package com.uxplima.enchants.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.random.RandomGenerator;

import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.application.port.EnchantPermissions;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.Rarity;
import com.uxplima.enchants.domain.acquisition.Rolls;
import com.uxplima.enchants.domain.acquisition.RouteSettings;

public final class RollAcquisition {

    private final ContentSource content;
    private final EnchantPermissions permissions;

    public RollAcquisition(ContentSource content, EnchantPermissions permissions) {
        this.content = Objects.requireNonNull(content, "content");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
    }

    public List<Rolls.Grant> run(
            UUID player,
            String material,
            int bonusLevel,
            AcquisitionRoute route,
            RouteSettings settings,
            RandomGenerator random) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(route, "route");
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(random, "random");
        if (!settings.enabled()) {
            return List.of();
        }
        return Rolls.roll(candidates(player, material, bonusLevel, route), settings, random);
    }

    private List<Rolls.Candidate> candidates(UUID player, String material, int bonusLevel, AcquisitionRoute route) {
        Catalogue catalogue = content.catalogue();
        List<Rolls.Candidate> candidates = new ArrayList<>();
        for (CustomEnchantment enchantment : catalogue.sorted()) {
            if (!enchantment.reachableThrough(route)) {
                continue;
            }
            if (route == AcquisitionRoute.TABLE && !enchantment.tableOffers(material)) {
                continue;
            }
            if (route == AcquisitionRoute.TABLE
                    && (!permissions.mayRollAtTable(player, enchantment) || !permissions.mayUse(player, enchantment))) {
                continue;
            }
            Rarity rarity = catalogue.rarityOf(enchantment).orElse(null);
            if (rarity == null || rarity.minimumLevel() > Math.max(1, bonusLevel)) {
                continue;
            }
            int level = enchantment.clampLevel(levelFor(bonusLevel, enchantment));
            double chance = rarity.chancePercent(route, level);
            if (chance <= 0.0) {
                continue;
            }
            candidates.add(new Rolls.Candidate(enchantment, level, chance));
        }
        return List.copyOf(candidates);
    }

    private static int levelFor(int bonusLevel, CustomEnchantment enchantment) {
        if (bonusLevel <= 1) {
            return 1;
        }
        int scaled = (int) Math.ceil(enchantment.maximumLevel() * Math.min(1.0, bonusLevel / 30.0));
        return Math.max(1, scaled);
    }
}
