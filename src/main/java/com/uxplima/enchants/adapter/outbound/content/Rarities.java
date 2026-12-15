package com.uxplima.enchants.adapter.outbound.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.uxplima.enchants.domain.Modifier;
import com.uxplima.enchants.domain.Rarity;

final class Rarities {

    static final String ROOT = "rarities";

    private static final String NAME = "name";
    private static final String ORDER = "order";
    private static final String MINIMUM_LEVEL = "minimum-level";
    private static final String TABLE_CHANCE = "table-chance";
    private static final String VILLAGER_CHANCE = "villager-chance";
    private static final String LOOT_CHANCE = "loot-chance";
    private static final String FISHING_CHANCE = "fishing-chance";
    private static final String MOB_DROP_CHANCE = "mob-drop-chance";
    private static final String RAID_CHANCE = "raid-chance";

    private Rarities() {}

    static List<Rarity> read(ContentFile file) {
        Objects.requireNonNull(file, "file");
        Map<String, ContentFile> blocks = file.children(ROOT);
        if (blocks.isEmpty()) {
            throw file.fail(ROOT, "names no rarity, so no enchantment could ever be rolled");
        }
        List<Rarity> rarities = new ArrayList<>();
        int order = 0;
        for (Map.Entry<String, ContentFile> entry : blocks.entrySet()) {
            order++;
            rarities.add(one(entry.getKey(), entry.getValue(), order));
        }
        return List.copyOf(rarities);
    }

    private static Rarity one(String id, ContentFile block, int fileOrder) {
        Modifier none = Modifier.constant(0.0);
        try {
            Modifier loot = Modifiers.read(block, LOOT_CHANCE, none);
            return new Rarity(
                    id,
                    Names.read(block, NAME, id),
                    Modifiers.read(block, TABLE_CHANCE, none),
                    block.integer(MINIMUM_LEVEL, 1),
                    Modifiers.read(block, VILLAGER_CHANCE, none),
                    loot,
                    block.integer(ORDER, fileOrder),
                    Modifiers.read(block, FISHING_CHANCE, loot),
                    Modifiers.read(block, MOB_DROP_CHANCE, loot),
                    Modifiers.read(block, RAID_CHANCE, loot));
        } catch (IllegalArgumentException refused) {
            throw block.fail(MINIMUM_LEVEL, reasonOf(refused));
        }
    }

    private static String reasonOf(IllegalArgumentException refused) {
        String message = refused.getMessage();
        return message == null ? "is not a rarity" : message;
    }
}
