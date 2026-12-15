package com.uxplima.enchants.adapter.outbound;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.ItemCharges;
import com.uxplima.enchants.application.ExplainLimit;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.application.port.PlayerPreferences;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentRules;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.limit.LimitCalculation;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class EnchantPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmenchants";

    private static final String HELD_RARITY = "held_rarity_";
    private static final String HELD_TYPE = "held_type_";
    private static final String HELD_LEVEL = "held_level_";
    private static final String COOLDOWN = "cooldown_";
    private static final String DEFINED_RARITY = "defined_rarity_";
    private static final String DEFINED_TYPE = "defined_type_";

    private static final String ZERO = "0";

    private final ContentSource content;
    private final EnchantedItems items;
    private final ItemCharges charges;
    private final PlayerPreferences preferences;
    private final ExplainLimit limits;
    private final Supplier<PluginSettings.Snapshot> settings;

    public EnchantPlaceholders(
            ContentSource content,
            EnchantedItems items,
            ItemCharges charges,
            PlayerPreferences preferences,
            ExplainLimit limits,
            Supplier<PluginSettings.Snapshot> settings) {
        this.content = Objects.requireNonNull(content, "content");
        this.items = Objects.requireNonNull(items, "items");
        this.charges = Objects.requireNonNull(charges, "charges");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.limits = Objects.requireNonNull(limits, "limits");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        Objects.requireNonNull(parameter, "parameter");
        String asked = parameter.toLowerCase(Locale.ROOT);
        Catalogue catalogue = content.catalogue();
        String aboutTheServer = server(asked, catalogue);
        if (aboutTheServer != null) {
            return aboutTheServer;
        }
        if (!(player instanceof Player online)) {
            return null;
        }
        return aboutThePlayer(online, asked, catalogue);
    }

    private @Nullable String server(String asked, Catalogue catalogue) {
        if ("defined".equals(asked)) {
            return String.valueOf(catalogue.size());
        }
        if (asked.startsWith(DEFINED_RARITY)) {
            return String.valueOf(
                    catalogue.ofRarity(asked.substring(DEFINED_RARITY.length())).size());
        }
        if (asked.startsWith(DEFINED_TYPE)) {
            return String.valueOf(
                    catalogue.ofType(asked.substring(DEFINED_TYPE.length())).size());
        }
        return null;
    }

    private @Nullable String aboutThePlayer(Player player, String asked, Catalogue catalogue) {
        ItemStack held = player.getInventory().getItemInMainHand();
        EnchantmentSet set = held.isEmpty() ? EnchantmentSet.empty() : items.read(held);
        EnchantmentRules rules = new EnchantmentRules(catalogue);
        LimitCalculation calculation = limits.run(player.getUniqueId(), set);

        return switch (asked) {
            case "held_count" -> String.valueOf(set.size());
            case "limit_total" -> String.valueOf(calculation.total());
            case "limit_used" -> String.valueOf(calculation.used());
            case "limit_left" -> String.valueOf(calculation.remaining());
            case "descriptions" -> String.valueOf(preferences.descriptionsOn(player.getUniqueId()));
            case "charges" -> String.valueOf(charges.left(held));
            case "charges_max" -> String.valueOf(settings.get().charges().maximum());
            default -> prefixed(player, asked, set, rules);
        };
    }

    private @Nullable String prefixed(Player player, String asked, EnchantmentSet set, EnchantmentRules rules) {
        if (asked.startsWith(HELD_RARITY)) {
            return String.valueOf(rules.countOfRarity(set, asked.substring(HELD_RARITY.length())));
        }
        if (asked.startsWith(HELD_TYPE)) {
            return String.valueOf(rules.countOfType(set, asked.substring(HELD_TYPE.length())));
        }
        if (asked.startsWith(HELD_LEVEL)) {
            return level(set, asked.substring(HELD_LEVEL.length()));
        }
        if (asked.startsWith(COOLDOWN)) {
            return cooldown(player, asked.substring(COOLDOWN.length()));
        }
        return null;
    }

    private static String level(EnchantmentSet set, String id) {
        try {
            return String.valueOf(set.level(EnchantmentId.of(id)).orElse(0));
        } catch (IllegalArgumentException notAnId) {
            return ZERO;
        }
    }

    private String cooldown(Player player, String id) {
        try {
            Instant until = preferences
                    .cooldownUntil(player.getUniqueId(), EnchantmentId.of(id))
                    .orElse(Instant.EPOCH);
            long seconds = Duration.between(Instant.now(), until).toSeconds();
            return String.valueOf(Math.max(0L, seconds));
        } catch (IllegalArgumentException notAnId) {
            return ZERO;
        }
    }
}
