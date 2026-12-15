package com.uxplima.enchants.adapter.outbound.display;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.EnchantmentBooks;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.uxmlib.item.Tooltips;

public final class ItemDisplay {

    private final EnchantedItems items;
    private final EnchantmentLore lore;
    private final EnchantmentBooks books;
    private final ContentSource content;

    public ItemDisplay(EnchantedItems items, EnchantmentLore lore, EnchantmentBooks books, ContentSource content) {
        this.items = Objects.requireNonNull(items, "items");
        this.lore = Objects.requireNonNull(lore, "lore");
        this.books = Objects.requireNonNull(books, "books");
        this.content = Objects.requireNonNull(content, "content");
    }

    public ItemStack decorate(
            ItemStack real,
            Locale locale,
            boolean descriptionsOn,
            PluginSettings.Display display,
            Predicate<EnchantmentId> conditionsMet) {
        return decorate(real, locale, descriptionsOn, display, PluginSettings.plainBooks(), conditionsMet);
    }

    public ItemStack decorate(
            ItemStack real,
            Locale locale,
            boolean descriptionsOn,
            PluginSettings.Display display,
            PluginSettings.Books bookStyle,
            Predicate<EnchantmentId> conditionsMet) {
        Objects.requireNonNull(real, "real");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(bookStyle, "bookStyle");
        Objects.requireNonNull(conditionsMet, "conditionsMet");

        Optional<ItemStack> book = decorateBook(real, locale, display, bookStyle);
        if (book.isPresent()) {
            return book.get();
        }
        EnchantmentSet set = items.read(real);
        Map<String, Integer> vanilla = vanillaOn(real);
        ItemStack copy = real.clone();
        if ((set.isEmpty() && vanilla.isEmpty()) || !display.enabled()) {
            return copy;
        }
        List<Component> lines = new ArrayList<>();
        List<Component> existing = copy.lore();
        if (existing != null) {
            lines.addAll(existing);
        }
        lines.addAll(upright(lore.lines(set, vanilla, locale, descriptionsOn, display, conditionsMet)));
        lines.addAll(upright(lore.chargeLine(real, locale)));
        copy.lore(lines);
        Tooltips.hide(copy, Tooltips.VANILLA_COMPONENTS);
        return copy;
    }

    private static List<Component> upright(List<Component> lines) {
        return lines.stream().map(ItemDisplay::upright).toList();
    }

    private static Component upright(Component line) {
        return line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    private static Map<String, Integer> vanillaOn(ItemStack real) {
        if (real.isEmpty() || real.getEnchantments().isEmpty()) {
            return Map.of();
        }
        Map<String, Integer> found = new java.util.LinkedHashMap<>();
        real.getEnchantments()
                .forEach((enchantment, level) -> found.put(enchantment.getKey().value(), level));
        return Map.copyOf(found);
    }

    private Optional<ItemStack> decorateBook(
            ItemStack real, Locale locale, PluginSettings.Display display, PluginSettings.Books bookStyle) {
        Optional<EnchantmentBooks.Stored> stored = books.read(real);
        if (stored.isEmpty()) {
            return Optional.empty();
        }
        Optional<CustomEnchantment> enchantment =
                content.catalogue().enchantment(stored.get().id());
        if (enchantment.isEmpty()) {
            return Optional.empty();
        }
        ItemStack copy = real.clone();
        copy.editMeta(meta -> {
            meta.displayName(
                    upright(lore.bookName(enchantment.get(), stored.get().level(), locale, bookStyle)));
            List<Component> lines =
                    upright(lore.bookLore(enchantment.get(), stored.get().level(), locale, display, bookStyle));
            if (!lines.isEmpty()) {
                meta.lore(lines);
            }
            meta.setEnchantmentGlintOverride(bookStyle.glow());
        });
        Tooltips.hide(copy, Tooltips.VANILLA_COMPONENTS);
        return Optional.of(copy);
    }
}
