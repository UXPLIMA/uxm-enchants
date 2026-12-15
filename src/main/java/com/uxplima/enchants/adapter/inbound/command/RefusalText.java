package com.uxplima.enchants.adapter.inbound.command;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.entity.Player;

import com.uxplima.enchants.adapter.inbound.EnchantmentText;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.message.Keys;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantType;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentRules;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class RefusalText {

    private final Messages messages;
    private final EnchantmentText text;
    private final ContentSource content;

    private final String limitCommand;

    public RefusalText(Messages messages, EnchantmentText text, ContentSource content, String limitCommand) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.text = Objects.requireNonNull(text, "text");
        this.content = Objects.requireNonNull(content, "content");
        this.limitCommand = Objects.requireNonNull(limitCommand, "limitCommand");
    }

    public void say(Player player, ApplyEnchantment.Result outcome, String material) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(material, "material");
        switch (outcome) {
            case ApplyEnchantment.Result.Applied ignored -> {}
            case ApplyEnchantment.Result.Unknown unknown ->
                messages.send(
                        player,
                        Keys.ENCHANT_UNKNOWN,
                        Text.placeholder("name", unknown.id().value()));
            case ApplyEnchantment.Result.NotPermitted refused ->
                messages.send(player, Keys.ENCHANT_NOT_PERMITTED, text.name(player, refused.enchantment()));
            case ApplyEnchantment.Result.WrongItem wrong ->
                messages.send(
                        player,
                        Keys.ENCHANT_WRONG_ITEM,
                        text.name(player, wrong.enchantment()),
                        Text.placeholder("item", material));
            case ApplyEnchantment.Result.Refused refused -> decision(player, refused.decision());
        }
    }

    private void decision(Player player, EnchantmentRules.Decision decision) {
        switch (decision) {
            case EnchantmentRules.Decision.Allowed ignored -> {}
            case EnchantmentRules.Decision.Conflicts conflict ->
                messages.send(
                        player, Keys.ENCHANT_CONFLICTS, Text.placeholder("other", nameOf(player, conflict.other())));
            case EnchantmentRules.Decision.ConflictsElsewhere elsewhere ->
                messages.send(player, Keys.ENCHANT_CONFLICTS, Text.placeholder("other", elsewhere.other()));
            case EnchantmentRules.Decision.MissingRequirement missing ->
                messages.send(
                        player, Keys.ENCHANT_REQUIRES, Text.placeholder("other", nameOf(player, missing.needed())));
            case EnchantmentRules.Decision.OverMaximumLevel over ->
                messages.send(
                        player, Keys.ENCHANT_OVER_MAXIMUM, Text.placeholder("maximum", String.valueOf(over.maximum())));
            case EnchantmentRules.Decision.LimitReached limit ->
                messages.send(
                        player,
                        Keys.ENCHANT_LIMIT_REACHED,
                        Text.placeholder("total", String.valueOf(limit.limit().total())),
                        Text.placeholder("command", limitCommand));
            case EnchantmentRules.Decision.TypeLimitReached type ->
                messages.send(
                        player,
                        Keys.ENCHANT_TYPE_LIMIT_REACHED,
                        Text.placeholder("type", typeName(player, type.type())));
        }
    }

    private String nameOf(Player viewer, EnchantmentId id) {
        Optional<CustomEnchantment> found = content.catalogue().enchantment(id);
        return found.map(enchantment -> enchantment.name().in(text.localeOf(viewer)))
                .orElseGet(id::value);
    }

    private String typeName(Player viewer, EnchantType type) {
        return type.name().in(text.localeOf(viewer));
    }
}
