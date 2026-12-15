package com.uxplima.enchants.adapter.outbound;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.World;

import com.uxplima.enchants.application.port.ClaimAccess;
import com.uxplima.uxmlib.claim.ClaimProvider;
import com.uxplima.uxmlib.claim.ClaimWorld;

public final class SeamClaimAccess implements ClaimAccess {

    private final ClaimProvider provider;
    private final Server server;

    public SeamClaimAccess(ClaimProvider provider, Server server) {
        this.provider = Objects.requireNonNull(provider, "provider");
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public boolean mayBuild(UUID player, String world, int x, int y, int z) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(world, "world");
        return trusted(player, world, x, z);
    }

    @Override
    public boolean mayDamage(UUID player, String world, int x, int y, int z) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(world, "world");
        return trusted(player, world, x, z);
    }

    @Override
    public boolean installed() {
        return provider.active();
    }

    private boolean trusted(UUID player, String world, int x, int z) {
        if (!provider.active()) {
            return true;
        }
        World found = server.getWorld(world);
        if (found == null) {
            return true;
        }
        Optional<ClaimProvider.ClaimLookup> claim = provider.claimAt(ClaimWorld.of(found), x, z);
        if (claim.isEmpty()) {
            return true;
        }
        return claim.get().isTrusted(player) && !claim.get().isBanned(player);
    }
}
