package com.uxplima.enchants.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;

public final class CombineItems {

    private final ApplyEnchantment apply;

    public CombineItems(ApplyEnchantment apply) {
        this.apply = Objects.requireNonNull(apply, "apply");
    }

    public Result run(UUID player, String material, EnchantmentSet target, EnchantmentSet sacrifice) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(sacrifice, "sacrifice");

        EnchantmentSet result = target;
        List<EnchantmentId> refused = new ArrayList<>();
        int added = 0;
        for (EnchantmentId id : sacrifice.ids()) {
            Optional<EnchantmentSet> merged =
                    merge(player, material, result, id, sacrifice.level(id).orElseThrow());
            if (merged.isEmpty()) {
                refused.add(id);
                continue;
            }
            result = merged.get();
            added++;
        }
        return new Result(result, added, List.copyOf(refused));
    }

    private Optional<EnchantmentSet> merge(
            UUID player, String material, EnchantmentSet into, EnchantmentId id, int incoming) {
        int held = into.level(id).orElse(0);
        int wanted = held == incoming ? held + 1 : Math.max(held, incoming);
        ApplyEnchantment.Result outcome = apply.run(player, material, into, id, wanted, AcquisitionRoute.ANVIL);
        if (outcome instanceof ApplyEnchantment.Result.Applied applied) {
            return Optional.of(applied.event().result());
        }
        if (outcome instanceof ApplyEnchantment.Result.Refused refused
                && refused.decision()
                        instanceof com.uxplima.enchants.domain.EnchantmentRules.Decision.OverMaximumLevel over) {
            ApplyEnchantment.Result retry =
                    apply.run(player, material, into, id, over.maximum(), AcquisitionRoute.ANVIL);
            if (retry instanceof ApplyEnchantment.Result.Applied applied) {
                return Optional.of(applied.event().result());
            }
        }
        return Optional.empty();
    }

    public record Result(EnchantmentSet result, int added, List<EnchantmentId> refused) {

        public Result {
            Objects.requireNonNull(result, "result");
            refused = List.copyOf(refused);
        }
    }
}
