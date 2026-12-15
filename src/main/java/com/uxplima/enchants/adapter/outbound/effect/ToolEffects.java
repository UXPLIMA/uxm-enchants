package com.uxplima.enchants.adapter.outbound.effect;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class ToolEffects {

    private ToolEffects() {}

    public static Map<String, Effect> all() {
        Map<String, Effect> effects = new LinkedHashMap<>();
        effects.put("repair-item", ToolEffects::repairItem);
        effects.put("give-experience", ToolEffects::giveExperience);
        return Map.copyOf(effects);
    }

    private static void repairItem(EffectContext context) {
        int amount = context.whole("amount", 0);
        if (amount <= 0) {
            return;
        }
        ItemMeta meta = context.item().getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            return;
        }
        damageable.setDamage(Math.max(0, damageable.getDamage() - amount));
        context.item().setItemMeta(meta);
    }

    private static void giveExperience(EffectContext context) {
        int amount = context.whole("amount", 0);
        if (amount > 0) {
            context.player().giveExp(amount);
        }
    }
}
