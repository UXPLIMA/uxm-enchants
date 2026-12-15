package com.uxplima.enchants.adapter.inbound.listener;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.RollAcquisition;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.acquisition.Rolls;
import com.uxplima.uxmlib.content.ContentNames;

public final class LootListener implements Listener {

    private final EnchantedItems items;
    private final RollAcquisition roll;
    private final ApplyEnchantment apply;
    private final Supplier<PluginSettings.Snapshot> settings;
    private final RandomGenerator random;

    public LootListener(
            EnchantedItems items,
            RollAcquisition roll,
            ApplyEnchantment apply,
            Supplier<PluginSettings.Snapshot> settings,
            RandomGenerator random) {
        this.items = Objects.requireNonNull(items, "items");
        this.roll = Objects.requireNonNull(roll, "roll");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.random = Objects.requireNonNull(random, "random");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onGenerate(LootGenerateEvent event) {
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.acquisition().loot().enabled()) {
            return;
        }
        if (!snapshot.worlds().allows(event.getWorld().getName())) {
            return;
        }
        for (ItemStack item : event.getLoot()) {
            if (item != null && !item.isEmpty()) {
                enchant(item, snapshot);
            }
        }
    }

    private void enchant(ItemStack item, PluginSettings.Snapshot snapshot) {
        List<Rolls.Grant> granted = roll.run(
                nobody(),
                ContentNames.upperOf(item),
                1,
                AcquisitionRoute.LOOT,
                snapshot.acquisition().loot(),
                random);
        if (granted.isEmpty()) {
            return;
        }
        EnchantmentSet set = items.read(item);
        for (Rolls.Grant grant : granted) {
            ApplyEnchantment.Result outcome = apply.run(
                    nobody(),
                    ContentNames.upperOf(item),
                    set,
                    grant.enchantment().id(),
                    grant.level(),
                    AcquisitionRoute.LOOT);
            if (outcome instanceof ApplyEnchantment.Result.Applied applied) {
                set = applied.event().result();
            }
        }
        items.write(item, set);
    }

    private static UUID nobody() {
        return new UUID(0L, 0L);
    }
}
