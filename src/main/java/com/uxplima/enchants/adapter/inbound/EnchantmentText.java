package com.uxplima.enchants.adapter.inbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.enchants.adapter.outbound.display.Roman;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class EnchantmentText {

    private final Messages messages;

    public EnchantmentText(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public Locale localeOf(Player viewer) {
        Objects.requireNonNull(viewer, "viewer");
        return messages.localeOf(viewer);
    }

    public TagResolver name(Player viewer, CustomEnchantment enchantment) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(enchantment, "enchantment");
        return Text.placeholder("name", enchantment.name().in(localeOf(viewer)));
    }

    public static TagResolver level(int level) {
        return Text.placeholder("roman", Roman.of(level));
    }

    public String names(
            Player viewer,
            Iterable<EnchantmentId> ids,
            java.util.function.Function<EnchantmentId, java.util.Optional<CustomEnchantment>> lookup,
            String separator,
            String whenEmpty) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(ids, "ids");
        Objects.requireNonNull(lookup, "lookup");
        Locale locale = localeOf(viewer);
        List<String> written = new ArrayList<>();
        for (EnchantmentId id : ids) {
            written.add(lookup.apply(id)
                    .map(enchantment -> enchantment.name().in(locale))
                    .orElse(id.value()));
        }
        return written.isEmpty() ? whenEmpty : String.join(separator, written);
    }
}
