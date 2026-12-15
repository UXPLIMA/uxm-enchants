package com.uxplima.enchants.adapter.outbound.effect;

import java.util.Locale;
import java.util.Objects;

import com.uxplima.uxmlib.condition.Condition;
import com.uxplima.uxmlib.condition.ItemCondition;
import com.uxplima.uxmlib.condition.MoneyCondition;
import com.uxplima.uxmlib.condition.PlaceholderCondition;

final class EffectConditions {

    private static final String MONEY = "money ";
    private static final String ITEM = "item ";

    private EffectConditions() {}

    static Condition read(String line) {
        Objects.requireNonNull(line, "line");
        String trimmed = line.strip();
        String lowered = trimmed.toLowerCase(Locale.ROOT);
        if (lowered.startsWith(MONEY)) {
            return MoneyCondition.parse(trimmed.substring(MONEY.length()));
        }
        if (lowered.startsWith(ITEM)) {
            return ItemCondition.parse(trimmed.substring(ITEM.length()));
        }
        return PlaceholderCondition.parse(trimmed);
    }
}
