package com.uxplima.enchants.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class EnchantmentSuggestions implements SuggestionSource {

    public static final String ENCHANTMENTS = "enchants-enchantments";

    public static final String GROUPS = "enchants-groups";

    private final ContentSource content;
    private final Function<Catalogue, List<String>> names;

    private EnchantmentSuggestions(ContentSource content, Function<Catalogue, List<String>> names) {
        this.content = Objects.requireNonNull(content, "content");
        this.names = Objects.requireNonNull(names, "names");
    }

    public static EnchantmentSuggestions enchantments(ContentSource content) {
        return new EnchantmentSuggestions(
                content,
                catalogue -> catalogue.sorted().stream()
                        .map(enchantment -> enchantment.id().value())
                        .toList());
    }

    public static EnchantmentSuggestions groups(ContentSource content) {
        return new EnchantmentSuggestions(content, catalogue -> {
            List<String> names = new java.util.ArrayList<>();
            catalogue.rarities().forEach(rarity -> names.add(rarity.id()));
            catalogue.types().forEach(type -> names.add(type.id()));
            return List.copyOf(names);
        });
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String partial = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : names.apply(content.catalogue())) {
            if (name.startsWith(partial)) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }
}
