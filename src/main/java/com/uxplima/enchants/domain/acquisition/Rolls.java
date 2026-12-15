package com.uxplima.enchants.domain.acquisition;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import com.uxplima.enchants.domain.CustomEnchantment;

public final class Rolls {

    private Rolls() {}

    public record Candidate(CustomEnchantment enchantment, int level, double chancePercent) {

        public Candidate {
            Objects.requireNonNull(enchantment, "enchantment");
            if (level < 1) {
                throw new IllegalArgumentException("a level starts at 1, got: " + level);
            }
        }
    }

    public record Grant(CustomEnchantment enchantment, int level) {

        public Grant {
            Objects.requireNonNull(enchantment, "enchantment");
        }
    }

    public static List<Grant> roll(List<Candidate> candidates, RouteSettings settings, RandomGenerator random) {
        Objects.requireNonNull(candidates, "candidates");
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(random, "random");
        if (!settings.enabled() || settings.cap() == 0) {
            return List.of();
        }

        List<Grant> granted = new ArrayList<>();
        double divisor = 1.0;
        for (Candidate candidate : candidates) {
            if (granted.size() >= settings.cap()) {
                break;
            }
            double chance = candidate.chancePercent() / divisor;
            if (random.nextDouble() * 100.0 < chance) {
                granted.add(new Grant(candidate.enchantment(), candidate.level()));
                divisor *= settings.reduction();
            }
        }
        return List.copyOf(granted);
    }
}
