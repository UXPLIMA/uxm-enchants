package com.uxplima.enchants.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantType;
import com.uxplima.enchants.domain.Rarity;
import com.uxplima.enchants.domain.Target;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

public final class Groups {

    private final ContentSource content;
    private final MenuWords words;

    public Groups(ContentSource content, MenuWords words) {
        this.content = Objects.requireNonNull(content, "content");
        this.words = Objects.requireNonNull(words, "words");
    }

    public record Group(String key, String name, String kind, List<CustomEnchantment> members) {

        public Group {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(kind, "kind");
            members = List.copyOf(members);
        }
    }

    public List<Group> all(MenuContext context) {
        Objects.requireNonNull(context, "context");
        Player viewer = context.viewer();
        Locale locale = words.localeOf(viewer);
        Catalogue catalogue = content.catalogue();
        List<Group> groups = new ArrayList<>();
        for (Rarity rarity : catalogue.rarities()) {
            add(groups, rarity.id(), rarity.name().in(locale), words.byRarity(viewer), catalogue.ofRarity(rarity.id()));
        }
        for (EnchantType type : catalogue.types()) {
            add(groups, type.id(), type.name().in(locale), words.byType(viewer), catalogue.ofType(type.id()));
        }
        for (Target target : catalogue.targets()) {
            add(
                    groups,
                    target.id(),
                    target.name().in(locale),
                    words.byTarget(viewer),
                    withTarget(catalogue, target.id()));
        }
        return List.copyOf(groups);
    }

    public Group of(MenuContext context) {
        Objects.requireNonNull(context, "context");
        return context.entry(Group.class);
    }

    private static void add(List<Group> groups, String key, String name, String kind, List<CustomEnchantment> members) {
        if (members.isEmpty()) {
            return;
        }
        groups.add(new Group(key, name, kind, members));
    }

    private static List<CustomEnchantment> withTarget(Catalogue catalogue, String targetId) {
        List<CustomEnchantment> found = new ArrayList<>();
        for (CustomEnchantment enchantment : catalogue.sorted()) {
            if (enchantment.targetIds().contains(targetId)) {
                found.add(enchantment);
            }
        }
        return List.copyOf(found);
    }
}
