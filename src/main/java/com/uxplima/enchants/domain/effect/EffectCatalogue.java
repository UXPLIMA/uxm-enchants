package com.uxplima.enchants.domain.effect;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class EffectCatalogue {

    private final Map<String, EffectKind> kinds;

    private EffectCatalogue(Map<String, EffectKind> kinds) {
        this.kinds = Collections.unmodifiableMap(kinds);
    }

    public static EffectCatalogue of(Collection<EffectKind> kinds) {
        Objects.requireNonNull(kinds, "kinds");
        Map<String, EffectKind> byId = new LinkedHashMap<>();
        for (EffectKind kind : kinds) {
            EffectKind clash = byId.put(kind.id(), kind);
            if (clash != null) {
                throw new IllegalArgumentException("two effects are named '" + kind.id() + "'");
            }
        }
        return new EffectCatalogue(byId);
    }

    public static EffectCatalogue builtins() {
        return of(List.of(
                EffectKind.of("damage", EffectScope.ENTITY, "amount"),
                EffectKind.of("heal", EffectScope.ENTITY, "amount"),
                EffectKind.of("feed", EffectScope.ENTITY, "amount"),
                EffectKind.of("ignite", EffectScope.ENTITY, "seconds"),
                EffectKind.of("potion", EffectScope.ENTITY, "type", "seconds", "amplifier"),
                EffectKind.of("launch", EffectScope.ENTITY, "power"),
                EffectKind.of("pull", EffectScope.ENTITY, "power"),
                EffectKind.of("extinguish", EffectScope.ENTITY),
                EffectKind.of("lightning", EffectScope.REGION),
                EffectKind.of("explode", EffectScope.REGION, "power"),
                EffectKind.of("vein-miner", EffectScope.REGION, "limit"),
                EffectKind.of("tree-feller", EffectScope.REGION, "limit"),
                EffectKind.of("smelt-drops", EffectScope.REGION),
                EffectKind.of("extra-drops", EffectScope.REGION, "multiplier"),
                EffectKind.of("repair-item", EffectScope.CASTER, "amount"),
                EffectKind.of("give-experience", EffectScope.CASTER, "amount")));
    }

    public Optional<EffectKind> byId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(kinds.get(id.trim().toLowerCase(Locale.ROOT)));
    }

    public Collection<EffectKind> all() {
        return kinds.values();
    }

    public List<String> names() {
        return List.copyOf(kinds.keySet());
    }
}
