package com.uxplima.enchants.adapter.inbound.gui;

import java.util.Locale;
import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.enchants.application.message.Keys;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class MenuWords {

    private final Messages messages;

    public MenuWords(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public Locale localeOf(Player viewer) {
        Objects.requireNonNull(viewer, "viewer");
        return messages.localeOf(viewer);
    }

    public String yesNo(Player viewer, boolean value) {
        Objects.requireNonNull(viewer, "viewer");
        return word(viewer, value ? Keys.MENU_YES : Keys.MENU_NO);
    }

    public String none(Player viewer) {
        Objects.requireNonNull(viewer, "viewer");
        return word(viewer, Keys.MENU_NONE);
    }

    public String byRarity(Player viewer) {
        Objects.requireNonNull(viewer, "viewer");
        return word(viewer, Keys.MENU_GROUP_RARITY);
    }

    public String byType(Player viewer) {
        Objects.requireNonNull(viewer, "viewer");
        return word(viewer, Keys.MENU_GROUP_TYPE);
    }

    public String byTarget(Player viewer) {
        Objects.requireNonNull(viewer, "viewer");
        return word(viewer, Keys.MENU_GROUP_TARGET);
    }

    private String word(Player viewer, Keys key) {
        return Text.plain(messages.render(viewer, key));
    }
}
