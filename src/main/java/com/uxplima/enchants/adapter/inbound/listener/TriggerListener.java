package com.uxplima.enchants.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import com.uxplima.enchants.adapter.outbound.effect.BlockBreakTreaty;
import com.uxplima.enchants.domain.effect.Trigger;
import org.jspecify.annotations.Nullable;

public final class TriggerListener implements Listener {

    private final Firing firing;
    private final BlockBreakTreaty treaty;

    public TriggerListener(Firing firing, BlockBreakTreaty treaty) {
        this.firing = Objects.requireNonNull(firing, "firing");
        this.treaty = Objects.requireNonNull(treaty, "treaty");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDamage(EntityDamageByEntityEvent event) {
        LivingEntity victim = event.getEntity() instanceof LivingEntity hurt ? hurt : null;
        Player attacker = attackerOf(event);
        if (attacker != null) {
            firing.run(attacker, Trigger.ATTACK, victim, null);
        }
        if (victim instanceof Player defender) {
            firing.run(defender, Trigger.DEFEND, attackerAsLiving(event), null);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        Player killer = dead.getKiller();
        if (killer != null) {
            firing.run(killer, Trigger.KILL, dead, null);
        }
        if (dead instanceof Player fallen) {
            firing.run(fallen, Trigger.DEATH, null, null);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBreak(BlockBreakEvent event) {
        if (treaty.claimedByAnother(event.getBlock())) {
            return;
        }
        firing.run(event.getPlayer(), Trigger.BLOCK_BREAK, null, event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlace(BlockPlaceEvent event) {
        firing.run(event.getPlayer(), Trigger.BLOCK_PLACE, null, event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onShoot(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player shooter) {
            firing.run(shooter, Trigger.SHOOT_BOW, null, null);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile.getShooter() instanceof Player shooter)) {
            return;
        }
        LivingEntity hit = event.getHitEntity() instanceof LivingEntity living ? living : null;
        firing.run(shooter, Trigger.PROJECTILE_HIT, hit, event.getHitBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent event) {
        firing.run(event.getPlayer(), Trigger.INTERACT, null, event.getClickedBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onFish(PlayerFishEvent event) {
        firing.run(event.getPlayer(), Trigger.FISH, null, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) {
            return;
        }
        firing.run(event.getPlayer(), Trigger.MOVE, null, null);
    }

    private static @Nullable Player attackerOf(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player direct) {
            return direct;
        }
        if (event.getDamager() instanceof Projectile shot && shot.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    private static @Nullable LivingEntity attackerAsLiving(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof LivingEntity living) {
            return living;
        }
        if (event.getDamager() instanceof Projectile shot && shot.getShooter() instanceof LivingEntity shooter) {
            return shooter;
        }
        return null;
    }
}
