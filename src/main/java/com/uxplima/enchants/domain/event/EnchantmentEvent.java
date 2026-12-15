package com.uxplima.enchants.domain.event;

import java.util.Objects;
import java.util.Set;

import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;

public sealed interface EnchantmentEvent {

    record Applied(EnchantmentId id, int level, EnchantmentSet result, Set<EnchantmentId> removed, AcquisitionRoute via)
            implements EnchantmentEvent {

        public Applied {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(result, "result");
            Objects.requireNonNull(via, "via");
            removed = Set.copyOf(removed);
        }
    }

    record Removed(EnchantmentId id, EnchantmentSet result) implements EnchantmentEvent {

        public Removed {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(result, "result");
        }
    }
}
