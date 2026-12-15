package com.uxplima.enchants.domain.effect;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.enchants.domain.Modifier;

public record EffectDefinition(
        String effectId,
        Map<String, Argument> arguments,
        Map<String, List<String>> lists,
        Modifier chancePercent,
        Modifier cooldownSeconds,
        Modifier delaySeconds,
        List<String> conditions,
        List<String> actions,
        MaterialFilter materials) {

    public EffectDefinition {
        Objects.requireNonNull(effectId, "effectId");
        Objects.requireNonNull(arguments, "arguments");
        Objects.requireNonNull(lists, "lists");
        Objects.requireNonNull(chancePercent, "chancePercent");
        Objects.requireNonNull(cooldownSeconds, "cooldownSeconds");
        Objects.requireNonNull(delaySeconds, "delaySeconds");
        Objects.requireNonNull(conditions, "conditions");
        Objects.requireNonNull(actions, "actions");
        Objects.requireNonNull(materials, "materials");
        arguments = Map.copyOf(arguments);
        lists = Map.copyOf(lists);
        conditions = List.copyOf(conditions);
        actions = List.copyOf(actions);
    }

    public Optional<Double> number(String name, int level) {
        Argument argument = arguments.get(name);
        if (argument instanceof Argument.Numeric number) {
            return Optional.of(number.value().valueAt(level));
        }
        return Optional.empty();
    }

    public int whole(String name, int level, int fallback) {
        return number(name, level).map(value -> (int) Math.round(value)).orElse(fallback);
    }

    public Optional<String> text(String name) {
        Argument argument = arguments.get(name);
        return argument instanceof Argument.Text word ? Optional.of(word.value()) : Optional.empty();
    }

    public List<String> list(String name) {
        return lists.getOrDefault(name, List.of());
    }
}
