package com.uxplima.enchants.adapter.inbound.command;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.enchants.adapter.inbound.gui.EnchantMenus;
import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.application.ExplainLimit;
import com.uxplima.enchants.application.ToggleDescriptions;
import com.uxplima.enchants.application.message.Keys;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantType;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.Rarity;
import com.uxplima.enchants.domain.limit.LimitCalculation;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = EnchantsCommand.KEY, fallbackName = "enchants", description = "Read what the enchantments do")
public final class EnchantsCommand {

    public static final String KEY = "enchants";

    private static final String USE = "uxmenchants.use";

    private final ContentSource content;
    private final EnchantMenus menus;
    private final EnchantedItems items;
    private final ExplainLimit limits;
    private final ToggleDescriptions descriptions;
    private final Messages messages;
    private final LanguageChoices choices;
    private final PluginSettings settings;

    public EnchantsCommand(
            ContentSource content,
            EnchantMenus menus,
            EnchantedItems items,
            ExplainLimit limits,
            ToggleDescriptions descriptions,
            Messages messages,
            LanguageChoices choices,
            PluginSettings settings) {
        this.content = Objects.requireNonNull(content, "content");
        this.menus = Objects.requireNonNull(menus, "menus");
        this.items = Objects.requireNonNull(items, "items");
        this.limits = Objects.requireNonNull(limits, "limits");
        this.descriptions = Objects.requireNonNull(descriptions, "descriptions");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.choices = Objects.requireNonNull(choices, "choices");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Permission(USE)
    @Subcommand("")
    @PlayerOnly
    public void open(Sender sender) {
        menus.openWiki(player(sender));
    }

    @Permission(USE)
    @FromConfig(value = "groups", fallbackName = "groups", description = "Open the grouped wiki")
    @PlayerOnly
    public void groups(Sender sender) {
        menus.openGrouped(player(sender));
    }

    @Permission(USE)
    @FromConfig(value = "info", fallbackName = "info", description = "Open the page of one enchantment")
    @PlayerOnly
    public void info(
            Sender sender, @Arg("enchantment") @SuggestUsing(EnchantmentSuggestions.ENCHANTMENTS) String name) {
        Player player = player(sender);
        Optional<CustomEnchantment> found = lookUp(name);
        if (found.isEmpty()) {
            messages.send(player, Keys.ENCHANT_UNKNOWN, Text.placeholder("name", name));
            return;
        }
        menus.openInfo(player, found.get());
    }

    @Permission(USE)
    @FromConfig(
            value = "list",
            fallbackName = "list",
            description = "Say what this server defines, one line per enchantment")
    public void list(Sender sender) {
        Catalogue catalogue = content.catalogue();
        List<CustomEnchantment> all = catalogue.sorted();
        if (all.isEmpty()) {
            messages.send(sender.bukkit(), Keys.LIST_EMPTY);
            return;
        }
        messages.send(sender.bukkit(), Keys.LIST_HEADER, Text.placeholder("count", String.valueOf(all.size())));
        java.util.Locale locale = messages.localeOf(sender.bukkit());
        for (CustomEnchantment enchantment : all) {
            messages.send(
                    sender.bukkit(),
                    Keys.LIST_ENTRY,
                    Text.placeholder("name", enchantment.name().in(locale)),
                    Text.placeholder("rarity", rarityOf(catalogue, enchantment, locale)),
                    Text.placeholder("type", typeOf(catalogue, enchantment, locale)));
        }
    }

    @Permission(USE)
    @FromConfig(value = "limit", fallbackName = "limit", description = "Print the whole limit calculation")
    @PlayerOnly
    public void limit(Sender sender) {
        Player player = player(sender);
        ItemStack held = player.getInventory().getItemInMainHand();
        EnchantmentSet set = held.isEmpty() ? EnchantmentSet.empty() : items.read(held);
        LimitCalculation calculation = limits.run(player.getUniqueId(), set);

        messages.send(player, Keys.LIMIT_HEADER);
        messages.send(player, Keys.LIMIT_BASE, Text.placeholder("base", String.valueOf(calculation.base())));
        if (calculation.raisedByNode()) {
            messages.send(
                    player,
                    Keys.LIMIT_NODE,
                    Text.placeholder("node", calculation.node()),
                    Text.placeholder("granted", String.valueOf(calculation.granted())));
        } else {
            messages.send(player, Keys.LIMIT_NO_NODE);
        }
        messages.send(
                player,
                Keys.LIMIT_USED,
                Text.placeholder("used", String.valueOf(calculation.used())),
                Text.placeholder("total", String.valueOf(calculation.total())));
        messages.send(player, Keys.LIMIT_LEFT, Text.placeholder("left", String.valueOf(calculation.remaining())));
    }

    @Permission(USE)
    @FromConfig(value = "descriptions", fallbackName = "descriptions")
    @PlayerOnly
    public void descriptions(Sender sender) {
        Player player = player(sender);
        boolean on = descriptions.run(player.getUniqueId());
        messages.send(player, on ? Keys.DESCRIPTIONS_ON : Keys.DESCRIPTIONS_OFF);
    }

    @Permission(USE)
    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads this plugin in")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = player(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", available(player)));
    }

    @Permission(USE)
    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = player(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<java.util.Locale> wanted = choices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", available(player)));
            return;
        }
        java.util.Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        choices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @Permission(USE)
    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = player(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        choices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmenchants.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmenchants.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, choices, () -> settings.current().language().forcedLocale());
    }

    private Component available(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                choices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<java.util.Locale> forced = settings.current().language().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Optional<CustomEnchantment> lookUp(String name) {
        try {
            return content.catalogue().enchantment(EnchantmentId.of(name));
        } catch (IllegalArgumentException notAnId) {
            return Optional.empty();
        }
    }

    private static String rarityOf(Catalogue catalogue, CustomEnchantment enchantment, java.util.Locale locale) {
        return catalogue
                .rarityOf(enchantment)
                .map(Rarity::name)
                .map(name -> name.in(locale))
                .orElseGet(enchantment::rarityId);
    }

    private static String typeOf(Catalogue catalogue, CustomEnchantment enchantment, java.util.Locale locale) {
        return catalogue
                .typeOf(enchantment)
                .map(EnchantType::name)
                .map(name -> name.in(locale))
                .orElseGet(enchantment::typeId);
    }

    private static Player player(Sender sender) {
        return (Player) sender.bukkit();
    }
}
