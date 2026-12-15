package com.uxplima.enchants.application.port;

import java.util.UUID;

public interface ClaimAccess {

    ClaimAccess PERMISSIVE = new ClaimAccess() {

        @Override
        public boolean mayBuild(UUID player, String world, int x, int y, int z) {
            return true;
        }

        @Override
        public boolean mayDamage(UUID player, String world, int x, int y, int z) {
            return true;
        }

        @Override
        public boolean installed() {
            return false;
        }
    };

    boolean mayBuild(UUID player, String world, int x, int y, int z);

    boolean mayDamage(UUID player, String world, int x, int y, int z);

    boolean installed();
}
