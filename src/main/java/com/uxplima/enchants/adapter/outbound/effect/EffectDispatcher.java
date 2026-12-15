package com.uxplima.enchants.adapter.outbound.effect;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.bukkit.entity.LivingEntity;

import com.uxplima.enchants.application.FireEnchantments;
import com.uxplima.enchants.domain.effect.EffectCatalogue;
import com.uxplima.enchants.domain.effect.EffectKind;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class EffectDispatcher {

    private final Scheduler scheduler;
    private final EffectCatalogue catalogue;
    private final Map<String, Effect> effects;
    private final Log log;

    public EffectDispatcher(Scheduler scheduler, EffectCatalogue catalogue, Map<String, Effect> effects, Log log) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.catalogue = Objects.requireNonNull(catalogue, "catalogue");
        this.effects = Map.copyOf(Objects.requireNonNull(effects, "effects"));
        this.log = Objects.requireNonNull(log, "log");
    }

    public static Map<String, Effect> shipped(BlockGuard guard) {
        Objects.requireNonNull(guard, "guard");
        Map<String, Effect> all = new LinkedHashMap<>();
        all.putAll(EntityEffects.all());
        all.putAll(new BlockEffects(guard).all());
        all.putAll(ToolEffects.all());
        return Map.copyOf(all);
    }

    public void run(List<FireEnchantments.Planned> planned, EffectTarget target) {
        Objects.requireNonNull(planned, "planned");
        Objects.requireNonNull(target, "target");
        for (FireEnchantments.Planned one : planned) {
            dispatch(one, target);
        }
    }

    private void dispatch(FireEnchantments.Planned planned, EffectTarget target) {
        EffectKind kind = catalogue.byId(planned.effect().effectId()).orElse(null);
        Effect effect = effects.get(planned.effect().effectId());
        if (kind == null || effect == null) {
            log.warn(
                    "event=effect_not_implemented effect={}: the content passed validation and then found "
                            + "no implementation, which is a defect in this build",
                    planned.effect().effectId());
            return;
        }
        EffectContext context = target.contextFor(planned);
        Duration delay = planned.delay();
        switch (kind.scope()) {
            case ENTITY -> onEntity(context.aim(), context, effect, delay);
            case CASTER -> onEntity(context.player(), context, effect, delay);
            case REGION -> onRegion(context, effect, delay);
            case NONE -> onAsync(context, effect, delay);
        }
    }

    private void onEntity(LivingEntity owner, EffectContext context, Effect effect, Duration delay) {
        if (delay.isZero()) {
            scheduler.entity(owner, () -> guarded(context, effect));
            return;
        }
        scheduler.entityLater(owner, delay, () -> guarded(context, effect));
    }

    private void onRegion(EffectContext context, Effect effect, Duration delay) {
        if (delay.isZero()) {
            scheduler.region(context.where(), () -> guarded(context, effect));
            return;
        }
        scheduler.regionLater(context.where(), delay, () -> guarded(context, effect));
    }

    private void onAsync(EffectContext context, Effect effect, Duration delay) {
        if (delay.isZero()) {
            scheduler.async(() -> guarded(context, effect));
            return;
        }
        scheduler.asyncLater(delay, () -> guarded(context, effect));
    }

    private void guarded(EffectContext context, Effect effect) {
        try {
            effect.apply(context);
        } catch (RuntimeException failed) {
            log.warn(
                    "event=effect_failed enchantment={} effect={}: the effect threw and was skipped",
                    context.enchantment().id().value(),
                    context.effect().effectId(),
                    failed);
        }
    }

    @FunctionalInterface
    public interface EffectTarget {

        EffectContext contextFor(FireEnchantments.Planned planned);
    }
}
