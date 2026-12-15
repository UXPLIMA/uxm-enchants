package com.uxplima.enchants.adapter.outbound.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.uxplima.enchants.domain.EnchantType;

final class Types {

    static final String ROOT = "types";

    private static final String NAME = "name";
    private static final String ORDER = "order";
    private static final String FORMAT = "format";
    private static final String LIMIT_PER_ITEM = "limit-per-item";
    private static final String GRINDSTONE = "grindstone-removable";

    private static final int UNLIMITED = -1;

    private Types() {}

    static List<EnchantType> read(ContentFile file) {
        Objects.requireNonNull(file, "file");
        Map<String, ContentFile> blocks = file.children(ROOT);
        if (blocks.isEmpty()) {
            throw file.fail(ROOT, "names no type, so no enchantment could be drawn");
        }
        List<EnchantType> types = new ArrayList<>();
        int order = 0;
        for (Map.Entry<String, ContentFile> entry : blocks.entrySet()) {
            order++;
            types.add(one(entry.getKey(), entry.getValue(), order));
        }
        return List.copyOf(types);
    }

    private static EnchantType one(String id, ContentFile block, int fileOrder) {
        int written = block.integer(LIMIT_PER_ITEM, UNLIMITED);
        if (written == 0 || written < UNLIMITED) {
            throw block.fail(LIMIT_PER_ITEM, "is " + written + ", and a limit is either -1 for none or 1 or more");
        }
        int limit = written == UNLIMITED ? EnchantType.NO_LIMIT : written;
        return new EnchantType(
                id,
                Names.read(block, NAME, id),
                block.string(FORMAT),
                limit,
                block.flag(GRINDSTONE, true),
                block.integer(ORDER, fileOrder));
    }
}
