package com.uxplima.enchants.application;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import com.uxplima.enchants.application.port.PlayerPreferences;

public final class ToggleDescriptions {

    private final PlayerPreferences preferences;
    private final Consumer<UUID> redraw;

    public ToggleDescriptions(PlayerPreferences preferences, Consumer<UUID> redraw) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.redraw = Objects.requireNonNull(redraw, "redraw");
    }

    public boolean run(UUID player) {
        Objects.requireNonNull(player, "player");
        boolean next = !preferences.descriptionsOn(player);
        preferences.setDescriptions(player, next);
        redraw.accept(player);
        return next;
    }
}
