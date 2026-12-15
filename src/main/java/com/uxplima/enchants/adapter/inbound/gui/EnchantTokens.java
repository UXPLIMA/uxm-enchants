package com.uxplima.enchants.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.uxplima.enchants.adapter.outbound.display.Numbers;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantType;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.Rarity;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

public final class EnchantTokens {

    private static final String ID = "enchant_id";
    private static final String NAME = "enchant_name";
    private static final String DESCRIPTION = "enchant_description";
    private static final String RARITY = "enchant_rarity";
    private static final String TYPE = "enchant_type";
    private static final String MAXIMUM = "enchant_maximum";
    private static final String TARGETS = "enchant_targets";
    private static final String CONFLICTS = "enchant_conflicts";
    private static final String REQUIRES = "enchant_requires";
    private static final String REMOVES = "enchant_removes";
    private static final String TABLE = "enchant_table";
    private static final String VILLAGER = "enchant_villager";
    private static final String LOOT = "enchant_loot";
    private static final String ANVIL = "enchant_anvil";

    private static final String SEPARATOR = ", ";

    private static final int FIRST_LEVEL = 1;

    private final ContentSource content;
    private final MenuWords words;

    public EnchantTokens(MenuBindings bindings, ContentSource content, MenuWords words) {
        Objects.requireNonNull(bindings, "bindings");
        this.content = Objects.requireNonNull(content, "content");
        this.words = Objects.requireNonNull(words, "words");

        bindings.placeholder(ID, context -> of(context).id().value());
        bindings.placeholder(NAME, context -> of(context).name().in(locale(context)));
        bindings.placeholder(DESCRIPTION, context -> describe(of(context), locale(context)));
        bindings.placeholder(RARITY, this::rarity);
        bindings.placeholder(TYPE, this::type);
        bindings.placeholder(MAXIMUM, context -> String.valueOf(of(context).maximumLevel()));
        bindings.placeholder(TARGETS, this::targets);
        bindings.placeholder(CONFLICTS, context -> names(context, of(context).conflicts()));
        bindings.placeholder(REQUIRES, context -> names(context, of(context).required()));
        bindings.placeholder(REMOVES, context -> names(context, of(context).removed()));
        bindings.placeholder(
                TABLE, context -> words.yesNo(context.viewer(), of(context).tableEnabled()));
        bindings.placeholder(
                VILLAGER, context -> words.yesNo(context.viewer(), of(context).villagerEnabled()));
        bindings.placeholder(
                LOOT, context -> words.yesNo(context.viewer(), of(context).lootEnabled()));
        bindings.placeholder(
                ANVIL, context -> words.yesNo(context.viewer(), of(context).anvilEnabled()));
    }

    private String describe(CustomEnchantment enchantment, Locale locale) {
        String written = enchantment.description().in(locale);
        if (written.indexOf('<') < 0) {
            return written;
        }
        String filled = written;
        for (Map.Entry<String, Double> number :
                enchantment.effectNumbersAt(FIRST_LEVEL).entrySet()) {
            filled = filled.replace("<" + number.getKey() + ">", Numbers.forAPlayer(number.getValue()));
        }
        return filled;
    }

    public static CustomEnchantment of(MenuContext context) {
        Objects.requireNonNull(context, "context");
        if (context.entry().isPresent()) {
            return context.entry(CustomEnchantment.class);
        }
        return context.subject(CustomEnchantment.class);
    }

    private Locale locale(MenuContext context) {
        return words.localeOf(context.viewer());
    }

    private String rarity(MenuContext context) {
        return content.catalogue()
                .rarityOf(of(context))
                .map(Rarity::name)
                .map(name -> name.in(locale(context)))
                .orElseGet(() -> of(context).rarityId());
    }

    private String type(MenuContext context) {
        return content.catalogue()
                .typeOf(of(context))
                .map(EnchantType::name)
                .map(name -> name.in(locale(context)))
                .orElseGet(() -> of(context).typeId());
    }

    private String targets(MenuContext context) {
        Catalogue catalogue = content.catalogue();
        Locale locale = locale(context);
        List<String> written = new ArrayList<>();
        for (String id : of(context).targetIds()) {
            written.add(
                    catalogue.target(id).map(target -> target.name().in(locale)).orElse(id));
        }
        return written.isEmpty() ? words.none(context.viewer()) : String.join(SEPARATOR, written);
    }

    private String names(MenuContext context, Iterable<EnchantmentId> ids) {
        Catalogue catalogue = content.catalogue();
        Locale locale = locale(context);
        List<String> written = new ArrayList<>();
        for (EnchantmentId id : ids) {
            written.add(catalogue
                    .enchantment(id)
                    .map(enchantment -> enchantment.name().in(locale))
                    .orElseGet(id::value));
        }
        return written.isEmpty() ? words.none(context.viewer()) : String.join(SEPARATOR, written);
    }
}
