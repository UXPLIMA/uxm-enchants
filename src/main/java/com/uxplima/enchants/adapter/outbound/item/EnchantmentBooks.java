package com.uxplima.enchants.adapter.outbound.item;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.uxmlib.item.Items;

public final class EnchantmentBooks {

    private static final String ID = "id";
    private static final String LEVEL = "level";

    private final NamespacedKey root;
    private final NamespacedKey idKey;
    private final NamespacedKey levelKey;
    private final Material material;

    public EnchantmentBooks(String namespace, String key, Material material) {
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(key, "key");
        this.root = new NamespacedKey(namespace, key);
        this.idKey = new NamespacedKey(namespace, ID);
        this.levelKey = new NamespacedKey(namespace, LEVEL);
        this.material = Objects.requireNonNull(material, "material");
    }

    public Material material() {
        return material;
    }

    public ItemStack create(EnchantmentId id, int level) {
        Objects.requireNonNull(id, "id");
        if (level < 1) {
            throw new IllegalArgumentException("a level starts at 1, got: " + level);
        }
        ItemStack book = new ItemStack(material);
        Items.editPdc(book, holder -> {
            PersistentDataContainer written = holder.getAdapterContext().newPersistentDataContainer();
            written.set(idKey, PersistentDataType.STRING, id.value());
            written.set(levelKey, PersistentDataType.INTEGER, level);
            holder.set(root, PersistentDataType.TAG_CONTAINER, written);
        });
        return book;
    }

    public Optional<Stored> read(ItemStack item) {
        Objects.requireNonNull(item, "item");
        if (item.isEmpty() || !item.hasItemMeta()) {
            return Optional.empty();
        }
        PersistentDataContainer written =
                item.getItemMeta().getPersistentDataContainer().get(root, PersistentDataType.TAG_CONTAINER);
        if (written == null) {
            return Optional.empty();
        }
        String id = written.get(idKey, PersistentDataType.STRING);
        Integer level = written.get(levelKey, PersistentDataType.INTEGER);
        if (id == null || level == null || level < 1) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Stored(EnchantmentId.of(id), level));
        } catch (IllegalArgumentException renamedSinceTheBookWasMade) {
            return Optional.empty();
        }
    }

    public record Stored(EnchantmentId id, int level) {

        public Stored {
            Objects.requireNonNull(id, "id");
            if (level < 1) {
                throw new IllegalArgumentException("a level starts at 1, got: " + level);
            }
        }
    }
}
