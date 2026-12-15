package com.uxplima.enchants.adapter.outbound.effect;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.inventory.ItemStack;

public final class BlockEffects {

    private static final int[][] NEIGHBOURS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private static final int TRUNK_REACH = 1;

    private final BlockGuard guard;

    public BlockEffects(BlockGuard guard) {
        this.guard = Objects.requireNonNull(guard, "guard");
    }

    public Map<String, Effect> all() {
        Map<String, Effect> effects = new LinkedHashMap<>();
        effects.put("lightning", BlockEffects::lightning);
        effects.put("explode", BlockEffects::explode);
        effects.put("vein-miner", this::veinMiner);
        effects.put("tree-feller", this::treeFeller);
        effects.put("smelt-drops", this::smeltDrops);
        effects.put("extra-drops", this::extraDrops);
        return Map.copyOf(effects);
    }

    private static void lightning(EffectContext context) {
        Location where = context.where();
        Objects.requireNonNull(where.getWorld(), "world").strikeLightning(where).setCausingPlayer(context.player());
    }

    private static void explode(EffectContext context) {
        Location where = context.where();
        float power = (float) context.number("power", 1.0);
        boolean fire = context.effect().text("fire").map(Boolean::parseBoolean).orElse(false);
        Objects.requireNonNull(where.getWorld(), "world").createExplosion(where, power, fire, false, context.player());
    }

    private void veinMiner(EffectContext context) {
        Block origin = context.touched().orElse(null);
        if (origin == null) {
            return;
        }
        breakAll(collect(context, origin, NEIGHBOURS, true), context.item());
    }

    private void treeFeller(EffectContext context) {
        Block origin = context.touched().orElse(null);
        if (origin == null) {
            return;
        }
        breakAll(collect(context, origin, corners(), false), context.item());
    }

    private static int[][] corners() {
        List<int[]> offsets = new ArrayList<>();
        for (int x = -TRUNK_REACH; x <= TRUNK_REACH; x++) {
            for (int y = 0; y <= TRUNK_REACH; y++) {
                for (int z = -TRUNK_REACH; z <= TRUNK_REACH; z++) {
                    if (x != 0 || y != 0 || z != 0) {
                        offsets.add(new int[] {x, y, z});
                    }
                }
            }
        }
        return offsets.toArray(new int[0][]);
    }

    private List<Block> collect(EffectContext context, Block origin, int[][] offsets, boolean sameTypeOnly) {
        int limit = Math.max(0, context.whole("limit", 0));
        Material started = context.brokenState().map(BlockState::getType).orElse(origin.getType());
        List<Block> found = new ArrayList<>();
        Set<Block> seen = new HashSet<>();
        Deque<Block> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && found.size() < limit) {
            Block at = queue.poll();
            for (int[] offset : offsets) {
                Block next = at.getRelative(offset[0], offset[1], offset[2]);
                if (!seen.add(next)) {
                    continue;
                }
                if (sameTypeOnly && next.getType() != started) {
                    continue;
                }
                if (!guard.mayBreak(context.player(), next, context.effect().materials())) {
                    continue;
                }
                found.add(next);
                queue.add(next);
                if (found.size() >= limit) {
                    break;
                }
            }
        }
        return List.copyOf(found);
    }

    private void breakAll(List<Block> blocks, ItemStack tool) {
        for (Block block : blocks) {
            guard.treaty().claim(block);
            try {
                block.breakNaturally(tool);
            } finally {
                guard.treaty().release(block);
            }
        }
    }

    private void smeltDrops(EffectContext context) {
        Block block = context.touched().orElse(null);
        if (block == null
                || !guard.mayBreak(context.player(), block, context.effect().materials())) {
            return;
        }
        Location where = block.getLocation();
        List<ItemStack> cooked = new ArrayList<>();
        for (ItemStack drop : block.getDrops(context.item(), context.player())) {
            cooked.add(Smelting.of(drop));
        }
        block.setType(Material.AIR, false);
        for (ItemStack drop : cooked) {
            Objects.requireNonNull(where.getWorld(), "world").dropItemNaturally(where, drop);
        }
    }

    private void extraDrops(EffectContext context) {
        Block block = context.touched().orElse(null);
        BlockState was = context.brokenState().orElse(null);
        if (block == null || was == null) {
            return;
        }
        String material = was.getType().name();
        if (!guard.mayBreak(context.player(), block, material, context.effect().materials())) {
            return;
        }
        int extra = Math.max(0, context.whole("multiplier", 1) - 1);
        Location where = block.getLocation();
        for (int round = 0; round < extra; round++) {
            for (ItemStack drop : was.getDrops(context.item(), context.player())) {
                Objects.requireNonNull(where.getWorld(), "world").dropItemNaturally(where, drop);
            }
        }
    }
}
