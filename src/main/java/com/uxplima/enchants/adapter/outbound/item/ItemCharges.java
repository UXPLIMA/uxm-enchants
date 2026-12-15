package com.uxplima.enchants.adapter.outbound.item;

import java.util.Objects;
import java.util.function.Supplier;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.uxmlib.content.ContentNames;
import com.uxplima.uxmlib.item.Items;
import com.uxplima.uxmlib.item.Pdc;

public final class ItemCharges {

    private final NamespacedKey key;
    private final Supplier<PluginSettings.Snapshot> settings;

    public ItemCharges(String namespace, Supplier<PluginSettings.Snapshot> settings) {
        Objects.requireNonNull(namespace, "namespace");
        this.key = new NamespacedKey(namespace, "charges");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    public boolean enabled() {
        return settings.get().charges().enabled();
    }

    public PluginSettings.Charges settings() {
        return settings.get().charges();
    }

    public int left(ItemStack item) {
        Objects.requireNonNull(item, "item");
        PluginSettings.Charges charges = settings.get().charges();
        if (!charges.enabled() || item.isEmpty()) {
            return charges.maximum();
        }
        return Pdc.read(item).getOrDefault(key, PersistentDataType.INTEGER, charges.maximum());
    }

    public boolean canFire(ItemStack item) {
        Objects.requireNonNull(item, "item");
        PluginSettings.Charges charges = settings.get().charges();
        return !charges.enabled() || left(item) >= charges.consume();
    }

    public void consume(ItemStack item) {
        Objects.requireNonNull(item, "item");
        PluginSettings.Charges charges = settings.get().charges();
        if (!charges.enabled()) {
            return;
        }
        write(item, Math.max(0, left(item) - charges.consume()));
    }

    public void recharge(ItemStack item) {
        Objects.requireNonNull(item, "item");
        PluginSettings.Charges charges = settings.get().charges();
        if (!charges.enabled()) {
            return;
        }
        write(item, Math.min(charges.maximum(), left(item) + charges.recharge()));
    }

    public boolean isFuel(ItemStack fuel) {
        Objects.requireNonNull(fuel, "fuel");
        PluginSettings.Charges charges = settings.get().charges();
        return charges.enabled() && ContentNames.upperOf(fuel).equals(charges.fuelMaterial());
    }

    private void write(ItemStack item, int value) {
        Items.editPdc(item, holder -> holder.set(key, PersistentDataType.INTEGER, value));
    }
}
