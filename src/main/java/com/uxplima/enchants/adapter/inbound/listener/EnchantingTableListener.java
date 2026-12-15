package com.uxplima.enchants.adapter.inbound.listener;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Enchantable;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.content.ContentLibrary;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.RollAcquisition;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.acquisition.Rolls;
import com.uxplima.uxmlib.content.ContentNames;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class EnchantingTableListener implements Listener {

    private static final int DEFAULT_ENCHANTABILITY = 1;

    private final EnchantedItems items;
    private final ContentLibrary content;
    private final RollAcquisition roll;
    private final ApplyEnchantment apply;
    private final Supplier<PluginSettings.Snapshot> settings;
    private final RandomGenerator random;

    private final com.uxplima.uxmlib.content.ForeignEnchantments foreign;
    private final Scheduler scheduler;

    public EnchantingTableListener(
            EnchantedItems items,
            ContentLibrary content,
            RollAcquisition roll,
            ApplyEnchantment apply,
            Supplier<PluginSettings.Snapshot> settings,
            RandomGenerator random,
            com.uxplima.uxmlib.content.ForeignEnchantments foreign,
            Scheduler scheduler) {
        this.items = Objects.requireNonNull(items, "items");
        this.content = Objects.requireNonNull(content, "content");
        this.roll = Objects.requireNonNull(roll, "roll");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.random = Objects.requireNonNull(random, "random");
        this.foreign = Objects.requireNonNull(foreign, "foreign");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlaceInTable(InventoryClickEvent event) {
        if (!settings.get().acquisition().table().enabled()) {
            return;
        }
        if (!(event.getView().getTopInventory() instanceof EnchantingInventory)) {
            return;
        }
        ItemStack placed = event.getCursor();
        if (placed.isEmpty() || !content.extraEnchantableItems().contains(ContentNames.upperOf(placed))) {
            return;
        }
        if (placed.getData(DataComponentTypes.ENCHANTABLE) == null) {
            placed.setData(DataComponentTypes.ENCHANTABLE, Enchantable.enchantable(DEFAULT_ENCHANTABILITY));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEnchant(EnchantItemEvent event) {
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.acquisition().table().enabled()) {
            return;
        }
        if (!snapshot.worlds().allows(event.getEnchanter().getWorld().getName())) {
            return;
        }
        ItemStack item = event.getItem();
        List<Rolls.Grant> granted = roll.run(
                event.getEnchanter().getUniqueId(),
                ContentNames.upperOf(item),
                event.getExpLevelCost(),
                AcquisitionRoute.TABLE,
                snapshot.acquisition().table(),
                random);
        if (granted.isEmpty()) {
            return;
        }
        Player enchanter = event.getEnchanter();
        Inventory table = event.getInventory();
        scheduler.entity(enchanter, () -> {
            if (!(table instanceof EnchantingInventory slot)) {
                return;
            }
            ItemStack result = slot.getItem();
            if (result == null || result.isEmpty() || result.getType() != item.getType()) {
                return;
            }
            write(enchanter, result, granted);
            slot.setItem(result);
        });
    }

    private void write(Player enchanter, ItemStack item, List<Rolls.Grant> granted) {
        EnchantmentSet set = items.read(item);
        for (Rolls.Grant grant : granted) {
            ApplyEnchantment.Result outcome = apply.run(
                    enchanter.getUniqueId(),
                    ContentNames.upperOf(item),
                    set,
                    grant.enchantment().id(),
                    grant.level(),
                    AcquisitionRoute.TABLE,
                    foreign.on(item).keySet());
            if (outcome instanceof ApplyEnchantment.Result.Applied applied) {
                set = applied.event().result();
            }
        }
        items.write(item, set);
    }
}
