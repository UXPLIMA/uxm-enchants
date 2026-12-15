package com.uxplima.enchants.adapter.inbound.listener;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import org.jspecify.annotations.Nullable;

public final class WielderShield implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (isTheWielder(event.getEntity(), event.getDamager(), event.getCause())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onCombust(EntityCombustByEntityEvent event) {
        if (event.getCombuster() instanceof LightningStrike bolt
                && sameAs(event.getEntity(), bolt.getCausingPlayer())) {
            event.setCancelled(true);
        }
    }

    private static boolean isTheWielder(Entity hurt, Entity by, EntityDamageEvent.DamageCause cause) {
        if (by instanceof LightningStrike bolt) {
            return sameAs(hurt, bolt.getCausingPlayer());
        }
        return cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION && by instanceof Player && by.equals(hurt);
    }

    private static boolean sameAs(Entity hurt, @Nullable Player wielder) {
        return wielder != null && wielder.equals(hurt);
    }
}
