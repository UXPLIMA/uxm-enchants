package com.uxplima.enchants.domain.effect;

import java.util.Locale;
import java.util.Optional;

public enum Trigger {
    ATTACK("attack"),

    DEFEND("defend"),

    KILL("kill"),

    DEATH("death"),

    BLOCK_BREAK("block-break"),

    BLOCK_PLACE("block-place"),

    SHOOT_BOW("shoot-bow"),

    PROJECTILE_HIT("projectile-hit"),

    INTERACT("interact"),

    FISH("fish"),

    MOVE("move"),

    PERIODIC("periodic");

    private final String id;

    Trigger(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<Trigger> byId(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = value.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        for (Trigger trigger : values()) {
            if (trigger.id.equals(wanted)) {
                return Optional.of(trigger);
            }
        }
        return Optional.empty();
    }
}
