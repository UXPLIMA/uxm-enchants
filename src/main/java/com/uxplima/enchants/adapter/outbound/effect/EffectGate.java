package com.uxplima.enchants.adapter.outbound.effect;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.MiniMessage;

import com.uxplima.enchants.domain.effect.EffectDefinition;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.condition.Condition;
import com.uxplima.uxmlib.condition.ConditionRequest;
import com.uxplima.uxmlib.condition.ItemStore;
import com.uxplima.uxmlib.condition.OperandResolver;
import com.uxplima.uxmlib.condition.Wallet;
import com.uxplima.uxmlib.condition.action.ActionContext;
import com.uxplima.uxmlib.condition.action.ActionCostException;
import com.uxplima.uxmlib.condition.action.ActionList;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class EffectGate {

    private final Server server;
    private final Messages messages;
    private final Wallet wallet;
    private final Log log;

    private final Map<List<String>, ConditionSet> conditions = new ConcurrentHashMap<>();

    private final Map<List<String>, ActionList> actions = new ConcurrentHashMap<>();

    private final Scheduler scheduler;
    private final Styler styler;

    public EffectGate(Server server, Scheduler scheduler, Wallet wallet, Log log, Messages messages, Styler styler) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.log = Objects.requireNonNull(log, "log");
        this.styler = Objects.requireNonNull(styler, "styler");
    }

    public static void check(List<String> conditionLines, List<String> actionLines) {
        Objects.requireNonNull(conditionLines, "conditionLines");
        Objects.requireNonNull(actionLines, "actionLines");
        parseConditions(conditionLines);
        ActionList.parse(actionLines);
    }

    public boolean allows(Player player, EffectDefinition effect) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(effect, "effect");
        if (effect.conditions().isEmpty()) {
            return true;
        }
        ConditionSet parsed = conditions.computeIfAbsent(effect.conditions(), EffectGate::parseSafely);
        if (parsed.broken()) {
            return false;
        }
        ConditionRequest request = ConditionRequest.builder(resolverFor(player))
                .player(player)
                .wallet(wallet)
                .itemStore(ItemStore.inventory())
                .build();
        for (Condition condition : parsed.conditions()) {
            if (!condition.test(request)) {
                return false;
            }
        }
        return true;
    }

    public void reward(Player player, EffectDefinition effect) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(effect, "effect");
        if (effect.actions().isEmpty()) {
            return;
        }
        ActionList list;
        try {
            list = actions.computeIfAbsent(effect.actions(), ActionList::parse);
        } catch (IllegalArgumentException unreadable) {
            log.warn("event=action_unreadable effect={}: the line was skipped", effect.effectId(), unreadable);
            return;
        }
        try {
            list.run(ActionContext.builder(resolverFor(player))
                    .style(line -> styler.tokens(line, messages.localeOf(player)))
                    .words(path ->
                            MiniMessage.miniMessage().serialize(messages.render(player, MessageKey.of(path, path))))
                    .perReader(
                            (each, path) -> MiniMessage.miniMessage()
                                    .serialize(messages.render(each, MessageKey.of(path, path))),
                            (each, line) -> styler.tokens(line, messages.localeOf(each)))
                    .player(player)
                    .target(player)
                    .broadcast(server)
                    .wallet(wallet)
                    .itemStore(ItemStore.inventory())
                    .consoleSink(
                            line -> scheduler.global(() -> server.dispatchCommand(server.getConsoleSender(), line)))
                    .barShown((reader, bar) -> {})
                    .playerSink(line -> server.dispatchCommand(player, line))
                    .later(takesTheBarDown(player))
                    .build());
        } catch (ActionCostException unaffordable) {
            log.warn(
                    "event=action_unaffordable effect={}: nothing was taken and nothing ran",
                    effect.effectId(),
                    unaffordable);
        }
    }

    private static OperandResolver resolverFor(Player player) {
        return (ignored, template) -> Operands.standard().resolve(player, template);
    }

    private static List<Condition> parseConditions(List<String> lines) {
        List<Condition> parsed = new java.util.ArrayList<>(lines.size());
        for (String line : lines) {
            parsed.add(EffectConditions.read(line));
        }
        return List.copyOf(parsed);
    }

    private static ConditionSet parseSafely(List<String> lines) {
        try {
            return new ConditionSet(parseConditions(lines), false);
        } catch (IllegalArgumentException unreadable) {
            return new ConditionSet(List.of(), true);
        }
    }

    private record ConditionSet(List<Condition> conditions, boolean broken) {}

    private BiConsumer<Duration, Runnable> takesTheBarDown(Player subject) {
        return (delay, what) -> scheduler.entityLater(subject, delay, what);
    }
}
