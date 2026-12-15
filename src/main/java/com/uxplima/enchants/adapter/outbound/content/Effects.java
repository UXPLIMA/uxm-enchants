package com.uxplima.enchants.adapter.outbound.content;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.uxplima.enchants.adapter.outbound.effect.EffectGate;
import com.uxplima.enchants.domain.Modifier;
import com.uxplima.enchants.domain.effect.Argument;
import com.uxplima.enchants.domain.effect.EffectCatalogue;
import com.uxplima.enchants.domain.effect.EffectDefinition;
import com.uxplima.enchants.domain.effect.EffectKind;
import com.uxplima.enchants.domain.effect.MaterialFilter;

final class Effects {

    static final String ROOT = "effects";

    private static final String EFFECT = "effect";
    private static final String CHANCE = "chance";
    private static final String COOLDOWN = "cooldown";
    private static final String DELAY = "delay";
    private static final String CONDITIONS = "conditions";
    private static final String ACTIONS = "actions";
    private static final String MATERIALS = "materials";
    private static final String WHITELIST = "whitelist";
    private static final String BLACKLIST = "blacklist";
    private static final String LISTS = "lists";

    private static final Set<String> RESERVED =
            Set.of(EFFECT, CHANCE, COOLDOWN, DELAY, CONDITIONS, ACTIONS, MATERIALS, LISTS);

    private Effects() {}

    static List<EffectDefinition> read(ContentFile file, EffectCatalogue catalogue) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(catalogue, "catalogue");
        List<EffectDefinition> effects = new ArrayList<>();
        for (ContentFile block : file.blocks(ROOT)) {
            effects.add(one(block, catalogue));
        }
        return List.copyOf(effects);
    }

    private static EffectDefinition one(ContentFile block, EffectCatalogue catalogue) {
        String id = block.string(EFFECT);
        EffectKind kind = catalogue
                .byId(id)
                .orElseThrow(() -> block.fail(EFFECT, "names '" + id + "', and no effect of ours is called that"));
        Map<String, Argument> arguments = arguments(block, kind);
        for (String required : kind.requiredArguments()) {
            if (!arguments.containsKey(required)) {
                throw block.fail(EFFECT, "is '" + id + "', which needs an argument called '" + required + "'");
            }
        }
        List<String> conditionLines = block.strings(CONDITIONS);
        List<String> actionLines = block.strings(ACTIONS);
        try {
            EffectGate.check(conditionLines, actionLines);
        } catch (IllegalArgumentException unreadable) {
            throw block.fail(CONDITIONS, "holds a line the condition engine cannot read: " + unreadable.getMessage());
        }
        return new EffectDefinition(
                kind.id(),
                arguments,
                lists(block),
                Modifiers.read(block, CHANCE, Modifier.constant(100.0)),
                Modifiers.read(block, COOLDOWN, Modifier.constant(0.0)),
                Modifiers.read(block, DELAY, Modifier.constant(0.0)),
                conditionLines,
                actionLines,
                materials(block));
    }

    private static Map<String, Argument> arguments(ContentFile block, EffectKind kind) {
        Map<String, Argument> arguments = new LinkedHashMap<>();
        for (String key : block.keys()) {
            if (RESERVED.contains(key)) {
                continue;
            }
            arguments.put(key, argument(block, key, kind));
        }
        return Map.copyOf(arguments);
    }

    private static Argument argument(ContentFile block, String key, EffectKind kind) {
        if (block.isList(key)) {
            return new Argument.Words(block.strings(key));
        }
        if (block.isNumber(key) || block.isBlock(key)) {
            return new Argument.Numeric(Modifiers.read(block, key));
        }
        if (block.isWord(key)) {
            return new Argument.Text(block.string(key));
        }
        throw block.fail(key, "is not a number, a word or a list, and effect '" + kind.id() + "' cannot read it");
    }

    private static Map<String, List<String>> lists(ContentFile block) {
        if (!block.has(LISTS)) {
            return Map.of();
        }
        ContentFile named = block.block(LISTS);
        Map<String, List<String>> lists = new LinkedHashMap<>();
        for (String key : named.keys()) {
            lists.put(key, named.strings(key));
        }
        return Map.copyOf(lists);
    }

    private static MaterialFilter materials(ContentFile block) {
        if (!block.has(MATERIALS)) {
            return MaterialFilter.ALLOW_ALL;
        }
        ContentFile filter = block.block(MATERIALS);
        return new MaterialFilter(filter.stringSet(WHITELIST), filter.stringSet(BLACKLIST));
    }
}
