package com.uxplima.enchants.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentRules;
import com.uxplima.enchants.domain.EnchantmentSet;

public final class GrindOff {

    private final ContentSource content;

    public GrindOff(ContentSource content) {
        this.content = Objects.requireNonNull(content, "content");
    }

    public Result run(EnchantmentSet current) {
        Objects.requireNonNull(current, "current");
        EnchantmentRules rules = new EnchantmentRules(content.catalogue());
        List<EnchantmentId> taken = new ArrayList<>();
        EnchantmentSet result = current;
        for (EnchantmentId id : current.ids()) {
            if (rules.grindstoneMayRemove(id)) {
                taken.add(id);
                result = result.without(id);
            }
        }
        return new Result(result, List.copyOf(taken));
    }

    public record Result(EnchantmentSet result, List<EnchantmentId> removed) {

        public Result {
            Objects.requireNonNull(result, "result");
            removed = List.copyOf(removed);
        }
    }
}
