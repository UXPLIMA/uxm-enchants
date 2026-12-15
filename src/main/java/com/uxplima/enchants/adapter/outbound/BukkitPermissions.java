package com.uxplima.enchants.adapter.outbound;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.enchants.application.port.EnchantPermissions;
import com.uxplima.enchants.application.port.LimitPermissions;
import com.uxplima.enchants.domain.CustomEnchantment;
import org.jspecify.annotations.Nullable;

public final class BukkitPermissions implements EnchantPermissions, LimitPermissions {

    private static final String TABLE_SUFFIX = ".table";

    private final Server server;
    private final Supplier<PluginSettings.Snapshot> settings;

    public BukkitPermissions(Server server, Supplier<PluginSettings.Snapshot> settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public boolean mayUse(UUID player, CustomEnchantment enchantment) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(enchantment, "enchantment");
        return has(player, enchantment.permission());
    }

    @Override
    public boolean mayRollAtTable(UUID player, CustomEnchantment enchantment) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(enchantment, "enchantment");
        return has(player, enchantment.permission() + TABLE_SUFFIX);
    }

    @Override
    public int grantedLimit(UUID player) {
        Objects.requireNonNull(player, "player");
        PluginSettings.Limit limit = settings.get().limit();
        Player online = server.getPlayer(player);
        if (online == null) {
            return 0;
        }
        int highest = 0;
        for (int number = limit.base() + 1; number <= limit.maximumFromNode(); number++) {
            if (online.hasPermission(limit.nodePrefix() + number)) {
                highest = number;
            }
        }
        return highest;
    }

    @Override
    public String node(UUID player) {
        Objects.requireNonNull(player, "player");
        int granted = grantedLimit(player);
        return granted == 0 ? "" : settings.get().limit().nodePrefix() + granted;
    }

    private boolean has(UUID player, String node) {
        if (node.isBlank()) {
            return true;
        }
        @Nullable Player online = server.getPlayer(player);
        return online != null && online.hasPermission(node);
    }
}
