package com.uxplima.enchants.adapter.outbound.effect;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.Registry;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class EntityEffects {

    private static final int TICKS_PER_SECOND = 20;

    private EntityEffects() {}

    public static Map<String, Effect> all() {
        Map<String, Effect> effects = new LinkedHashMap<>();
        effects.put("damage", EntityEffects::damage);
        effects.put("heal", EntityEffects::heal);
        effects.put("feed", EntityEffects::feed);
        effects.put("ignite", EntityEffects::ignite);
        effects.put("potion", EntityEffects::potion);
        effects.put("launch", EntityEffects::launch);
        effects.put("pull", EntityEffects::pull);
        effects.put("extinguish", EntityEffects::extinguish);
        return Map.copyOf(effects);
    }

    private static Location swing(EffectContext context) {
        return Objects.requireNonNull(context.player().getLocation(), "location");
    }

    private static void damage(EffectContext context) {
        double amount = context.number("amount", 0.0);
        if (amount > 0.0) {
            context.aim().damage(amount, context.player());
        }
    }

    private static void heal(EffectContext context) {
        LivingEntity target = context.aim();
        double amount = context.number("amount", 0.0);
        if (amount <= 0.0) {
            return;
        }
        double ceiling = maximumHealthOf(target);
        target.setHealth(Math.min(ceiling, target.getHealth() + amount));
    }

    private static double maximumHealthOf(LivingEntity target) {
        var attribute = target.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        return attribute == null ? target.getHealth() : attribute.getValue();
    }

    private static void feed(EffectContext context) {
        if (context.aim() instanceof Player fed) {
            int amount = context.whole("amount", 0);
            fed.setFoodLevel(Math.min(20, fed.getFoodLevel() + amount));
        }
    }

    private static void ignite(EffectContext context) {
        int seconds = context.whole("seconds", 0);
        if (seconds > 0) {
            context.aim().setFireTicks(seconds * TICKS_PER_SECOND);
        }
    }

    private static void extinguish(EffectContext context) {
        context.aim().setFireTicks(0);
    }

    private static void potion(EffectContext context) {
        String written = context.effect().text("type").orElse("");
        PotionEffectType type = Registry.EFFECT.get(
                org.bukkit.NamespacedKey.minecraft(written.trim().toLowerCase(Locale.ROOT)));
        if (type == null) {
            return;
        }
        int seconds = context.whole("seconds", 0);
        int amplifier = Math.max(0, context.whole("amplifier", 1) - 1);
        if (seconds > 0) {
            context.aim().addPotionEffect(new PotionEffect(type, seconds * TICKS_PER_SECOND, amplifier));
        }
    }

    private static void launch(EffectContext context) {
        LivingEntity target = context.aim();
        double power = context.number("power", 0.0);
        if (power <= 0.0) {
            return;
        }
        Vector away = context.aimedAt().toVector().subtract(swing(context).toVector());
        if (away.lengthSquared() < 1.0e-6) {
            away = swing(context).getDirection();
        }
        target.setVelocity(away.normalize().multiply(power).setY(Math.max(0.2, power / 2.0)));
    }

    private static void pull(EffectContext context) {
        LivingEntity target = context.aim();
        double power = context.number("power", 0.0);
        if (power <= 0.0) {
            return;
        }
        Vector towards = swing(context).toVector().subtract(context.aimedAt().toVector());
        if (towards.lengthSquared() < 1.0e-6) {
            return;
        }
        target.setVelocity(towards.normalize().multiply(power));
    }
}
