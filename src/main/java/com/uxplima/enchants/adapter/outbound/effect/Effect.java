package com.uxplima.enchants.adapter.outbound.effect;

@FunctionalInterface
public interface Effect {

    void apply(EffectContext context);
}
