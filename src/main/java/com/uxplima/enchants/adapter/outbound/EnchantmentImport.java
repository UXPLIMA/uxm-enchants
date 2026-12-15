package com.uxplima.enchants.adapter.outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;

import com.uxplima.enchants.adapter.outbound.display.Roman;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.uxmlib.text.Text;

public final class EnchantmentImport {

    public static final String LORE = "lore";

    public static final String REGISTRY = "registry";

    public static final List<String> KNOWN = List.of(LORE, REGISTRY);

    private final ContentSource content;
    private final EnchantedItems items;

    public EnchantmentImport(ContentSource content, EnchantedItems items) {
        this.content = Objects.requireNonNull(content, "content");
        this.items = Objects.requireNonNull(items, "items");
    }

    public static boolean knows(String product) {
        Objects.requireNonNull(product, "product");
        return KNOWN.contains(product.trim().toLowerCase(Locale.ROOT));
    }

    public int read(ItemStack item, String product) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(product, "product");
        if (item.isEmpty()) {
            return 0;
        }
        return switch (product.trim().toLowerCase(Locale.ROOT)) {
            case LORE -> fromLore(item);
            case REGISTRY -> fromRegistry(item);
            default -> 0;
        };
    }

    private int fromLore(ItemStack item) {
        List<Component> lore = item.lore();
        if (lore == null || lore.isEmpty()) {
            return 0;
        }
        EnchantmentSet found = items.read(item);
        List<Component> left = new ArrayList<>();
        int brought = 0;
        for (Component line : lore) {
            Optional<Match> match = matchOf(Text.plain(line));
            if (match.isEmpty()) {
                left.add(line);
                continue;
            }
            found = found.with(match.get().enchantment().id(), match.get().level());
            brought++;
        }
        if (brought == 0) {
            return 0;
        }
        item.lore(left.isEmpty() ? null : left);
        items.write(item, found);
        return brought;
    }

    private int fromRegistry(ItemStack item) {
        Map<Enchantment, Integer> written = item.getEnchantments();
        if (written.isEmpty()) {
            return 0;
        }
        EnchantmentSet found = items.read(item);
        int brought = 0;
        for (Map.Entry<Enchantment, Integer> entry : written.entrySet()) {
            NamespacedKey key = entry.getKey().getKey();
            Optional<CustomEnchantment> ours = ourEnchantmentNamed(key.getKey());
            if (ours.isEmpty()) {
                continue;
            }
            found = found.with(ours.get().id(), ours.get().clampLevel(entry.getValue()));
            item.removeEnchantment(entry.getKey());
            brought++;
        }
        if (brought > 0) {
            items.write(item, found);
        }
        return brought;
    }

    private Optional<CustomEnchantment> ourEnchantmentNamed(String key) {
        try {
            return content.catalogue().enchantment(com.uxplima.enchants.domain.EnchantmentId.of(key));
        } catch (IllegalArgumentException notOurShape) {
            return Optional.empty();
        }
    }

    private Optional<Match> matchOf(String line) {
        String plain = line.trim();
        if (plain.isEmpty()) {
            return Optional.empty();
        }
        List<CustomEnchantment> byLongestName =
                new ArrayList<>(content.catalogue().sorted());
        byLongestName.sort((left, right) -> Integer.compare(longestNameOf(right), longestNameOf(left)));
        for (CustomEnchantment enchantment : byLongestName) {
            Optional<Match> found = matchOne(plain, enchantment);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private static int longestNameOf(CustomEnchantment enchantment) {
        int longest = 0;
        for (String written : namesOf(enchantment)) {
            longest = Math.max(longest, written.length());
        }
        return longest;
    }

    private Optional<Match> matchOne(String line, CustomEnchantment enchantment) {
        for (String written : namesOf(enchantment)) {
            if (written.isBlank() || !line.regionMatches(true, 0, written, 0, written.length())) {
                continue;
            }
            String after = line.substring(written.length()).trim();
            return Optional.of(new Match(enchantment, levelOf(after, enchantment)));
        }
        return Optional.empty();
    }

    private static int levelOf(String after, CustomEnchantment enchantment) {
        if (after.isEmpty()) {
            return 1;
        }
        for (int level = enchantment.maximumLevel(); level >= 1; level--) {
            if (after.equalsIgnoreCase(Roman.of(level)) || after.equals(String.valueOf(level))) {
                return level;
            }
        }
        return 1;
    }

    private static List<String> namesOf(CustomEnchantment enchantment) {
        List<String> written = new ArrayList<>(enchantment.name().values().values());
        written.add(enchantment.name().fallback());
        return List.copyOf(written);
    }

    private record Match(CustomEnchantment enchantment, int level) {

        private Match {
            Objects.requireNonNull(enchantment, "enchantment");
        }
    }
}
