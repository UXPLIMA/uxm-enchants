package com.uxplima.enchants.adapter.outbound.effect;

import java.util.List;
import java.util.Objects;

import org.bukkit.block.Block;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

@SuppressWarnings("deprecation")
public final class BlockBreakTreaty {

    private final Plugin plugin;
    private final boolean enabled;
    private final String key;

    public BlockBreakTreaty(Plugin plugin, boolean enabled, String key) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.enabled = enabled;
        this.key = Objects.requireNonNull(key, "key");
    }

    public boolean claimedByAnother(Block block) {
        Objects.requireNonNull(block, "block");
        if (!enabled) {
            return false;
        }
        List<MetadataValue> written = block.getMetadata(key);
        for (MetadataValue value : written) {
            if (value.asBoolean()) {
                return true;
            }
        }
        return false;
    }

    public void claim(Block block) {
        Objects.requireNonNull(block, "block");
        if (!enabled) {
            return;
        }
        block.setMetadata(key, new FixedMetadataValue(plugin, true));
    }

    public void release(Block block) {
        Objects.requireNonNull(block, "block");
        if (!enabled) {
            return;
        }
        block.removeMetadata(key, plugin);
    }
}
