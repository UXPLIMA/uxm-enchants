package com.uxplima.enchants.adapter.inbound.listener;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Raider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.RollAcquisition;
import com.uxplima.enchants.domain.AcquisitionRoute;

public final class WorldLootListener implements Listener {

    private final WorldLoot loot;
    private final Supplier<PluginSettings.Snapshot> settings;

    public WorldLootListener(
            EnchantedItems items,
            RollAcquisition roll,
            ApplyEnchantment apply,
            Supplier<PluginSettings.Snapshot> settings,
            RandomGenerator random) {
        this.loot = new WorldLoot(items, roll, apply, random);
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }
        if (!(event.getCaught() instanceof Item caught)) {
            return;
        }
        PluginSettings.Snapshot snapshot =
                allowed(AcquisitionRoute.FISHING, event.getPlayer().getWorld().getName());
        if (snapshot == null) {
            return;
        }
        ItemStack stack = caught.getItemStack();
        loot.enchant(stack, AcquisitionRoute.FISHING, snapshot);
        caught.setItemStack(stack);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDeath(EntityDeathEvent event) {
        Entity dead = event.getEntity();
        AcquisitionRoute route = dead instanceof Raider ? AcquisitionRoute.RAID : AcquisitionRoute.MOB_DROP;
        PluginSettings.Snapshot snapshot = allowed(route, dead.getWorld().getName());
        if (snapshot == null) {
            return;
        }
        for (ItemStack drop : event.getDrops()) {
            if (drop != null) {
                loot.enchant(drop, route, snapshot);
            }
        }
    }

    private PluginSettings.@org.jspecify.annotations.Nullable Snapshot allowed(AcquisitionRoute route, String world) {
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.acquisition().of(route).enabled() || !snapshot.worlds().allows(world)) {
            return null;
        }
        return snapshot;
    }
}
