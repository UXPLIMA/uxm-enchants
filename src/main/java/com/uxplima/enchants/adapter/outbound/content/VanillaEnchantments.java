package com.uxplima.enchants.adapter.outbound.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.enchants.domain.VanillaDisplay;

final class VanillaEnchantments {

    static final String ROOT = "vanilla";

    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String TYPE = "type";

    private VanillaEnchantments() {}

    static List<VanillaDisplay> read(ContentFile file) {
        Objects.requireNonNull(file, "file");
        Map<String, ContentFile> blocks = file.children(ROOT);
        List<VanillaDisplay> found = new ArrayList<>();
        for (Map.Entry<String, ContentFile> entry : blocks.entrySet()) {
            found.add(one(entry.getKey(), entry.getValue()));
        }
        return List.copyOf(found);
    }

    private static VanillaDisplay one(String key, ContentFile block) {
        String type = block.string(TYPE, "");
        return new VanillaDisplay(
                key,
                Names.read(block, NAME, key),
                Names.read(block, DESCRIPTION, ""),
                type.isBlank() ? Optional.empty() : Optional.of(type));
    }
}
