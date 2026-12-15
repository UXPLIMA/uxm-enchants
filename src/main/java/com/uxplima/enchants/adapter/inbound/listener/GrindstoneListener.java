package com.uxplima.enchants.adapter.inbound.listener;

import java.util.Objects;
import java.util.function.Supplier;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.application.GrindOff;
import com.uxplima.enchants.domain.EnchantmentSet;

public final class GrindstoneListener implements Listener {

    private final EnchantedItems items;
    private final GrindOff grind;
    private final Supplier<PluginSettings.Snapshot> settings;

    public GrindstoneListener(EnchantedItems items, GrindOff grind, Supplier<PluginSettings.Snapshot> settings) {
        this.items = Objects.requireNonNull(items, "items");
        this.grind = Objects.requireNonNull(grind, "grind");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepare(PrepareGrindstoneEvent event) {
        if (!settings.get().grindstone().enabled()) {
            return;
        }
        ItemStack result = event.getResult();
        if (result == null || result.isEmpty()) {
            return;
        }
        EnchantmentSet carried = carriedBy(event);
        if (carried.isEmpty()) {
            return;
        }
        GrindOff.Result outcome = grind.run(carried);
        ItemStack drawn = result.clone();
        items.write(drawn, outcome.result());
        event.setResult(drawn);
    }

    private EnchantmentSet carriedBy(PrepareGrindstoneEvent event) {
        ItemStack upper = event.getInventory().getUpperItem();
        ItemStack lower = event.getInventory().getLowerItem();
        EnchantmentSet fromUpper = upper == null ? EnchantmentSet.empty() : items.read(upper);
        return fromUpper.isEmpty() && lower != null ? items.read(lower) : fromUpper;
    }
}
