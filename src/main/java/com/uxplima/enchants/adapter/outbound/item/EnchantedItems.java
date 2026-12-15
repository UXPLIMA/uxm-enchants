package com.uxplima.enchants.adapter.outbound.item;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import io.papermc.paper.datacomponent.DataComponentTypes;

import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.uxmlib.item.Items;
import org.jspecify.annotations.Nullable;

public final class EnchantedItems {

    private final NamespacedKey root;

    private final boolean glint;

    public EnchantedItems(String namespace, String key, boolean glint) {
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(key, "key");
        this.root = new NamespacedKey(namespace, key);
        this.glint = glint;
    }

    public NamespacedKey key() {
        return root;
    }

    public EnchantmentSet read(ItemStack item) {
        Objects.requireNonNull(item, "item");
        if (item.isEmpty()) {
            return EnchantmentSet.empty();
        }
        PersistentDataContainer container = readContainer(item);
        if (container == null) {
            return EnchantmentSet.empty();
        }
        Map<EnchantmentId, Integer> levels = new LinkedHashMap<>();
        for (NamespacedKey written : container.getKeys()) {
            Integer level = container.get(written, PersistentDataType.INTEGER);
            if (level == null || level < 1) {
                continue;
            }
            readId(written).ifPresent(id -> levels.put(id, level));
        }
        return new EnchantmentSet(levels);
    }

    public boolean carriesAny(ItemStack item) {
        Objects.requireNonNull(item, "item");
        PersistentDataContainer container = readContainer(item);
        return container != null && !container.getKeys().isEmpty();
    }

    public void write(ItemStack item, EnchantmentSet set) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(set, "set");
        Items.editPdc(item, holder -> {
            if (set.isEmpty()) {
                holder.remove(root);
                return;
            }
            PersistentDataContainer container = holder.getAdapterContext().newPersistentDataContainer();
            for (EnchantmentId id : set.ids()) {
                container.set(
                        keyOf(id), PersistentDataType.INTEGER, set.level(id).orElseThrow());
            }
            holder.set(root, PersistentDataType.TAG_CONTAINER, container);
        });
        applyGlint(item, !set.isEmpty());
    }

    public void strip(ItemStack item) {
        Objects.requireNonNull(item, "item");
        write(item, EnchantmentSet.empty());
    }

    private void applyGlint(ItemStack item, boolean wanted) {
        if (!glint) {
            return;
        }
        if (wanted) {
            item.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
            return;
        }
        Boolean current = item.getData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
        if (current != null && current) {
            item.unsetData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }

    private @Nullable PersistentDataContainer readContainer(ItemStack item) {
        if (item.isEmpty() || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(root, PersistentDataType.TAG_CONTAINER);
    }

    private NamespacedKey keyOf(EnchantmentId id) {
        return new NamespacedKey(root.getNamespace(), id.value());
    }

    private static Optional<EnchantmentId> readId(NamespacedKey key) {
        try {
            return Optional.of(EnchantmentId.of(key.getKey()));
        } catch (IllegalArgumentException notOurShape) {
            return Optional.empty();
        }
    }
}
