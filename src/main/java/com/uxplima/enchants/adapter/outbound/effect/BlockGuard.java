package com.uxplima.enchants.adapter.outbound.effect;

import java.util.Objects;
import java.util.function.Supplier;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.application.port.ClaimAccess;
import com.uxplima.enchants.domain.effect.MaterialFilter;
import com.uxplima.uxmlib.content.ContentNames;

public final class BlockGuard {

    private final Supplier<PluginSettings.Snapshot> settings;
    private final ClaimAccess claims;
    private final BlockBreakTreaty treaty;

    public BlockGuard(Supplier<PluginSettings.Snapshot> settings, ClaimAccess claims, BlockBreakTreaty treaty) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.treaty = Objects.requireNonNull(treaty, "treaty");
    }

    public BlockBreakTreaty treaty() {
        return treaty;
    }

    public boolean mayBreak(Player player, Block block, MaterialFilter effectFilter) {
        Objects.requireNonNull(block, "block");
        return mayBreak(player, block, ContentNames.upperOf(block), effectFilter);
    }

    public boolean mayBreak(Player player, Block block, String material, MaterialFilter effectFilter) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(effectFilter, "effectFilter");
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.worlds().allows(block.getWorld().getName())) {
            return false;
        }
        if (!effectFilter.and(snapshot.globalMaterials()).allows(material)) {
            return false;
        }
        if (treaty.claimedByAnother(block)) {
            return false;
        }
        return claims.mayBuild(
                player.getUniqueId(), block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }
}
