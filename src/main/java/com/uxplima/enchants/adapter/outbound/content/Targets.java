package com.uxplima.enchants.adapter.outbound.content;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.uxplima.enchants.domain.SlotGroup;
import com.uxplima.enchants.domain.Target;

final class Targets {

    static final String ROOT = "targets";

    static final String EXTRA_ENCHANTABLE = "extra-enchantable-items";

    static final String SETS = "sets";

    static final String SET_PREFIX = "@";

    private static final String NAME = "name";

    private static final String ITEMS = "items";
    private static final String SLOTS = "slots";

    private Targets() {}

    static List<Target> read(ContentFile file) {
        Objects.requireNonNull(file, "file");
        Map<String, ContentFile> blocks = file.children(ROOT);
        if (blocks.isEmpty()) {
            throw file.fail(ROOT, "names no target, so no enchantment could sit on an item");
        }
        List<Target> targets = new ArrayList<>();
        for (Map.Entry<String, ContentFile> entry : blocks.entrySet()) {
            targets.add(one(entry.getKey(), entry.getValue()));
        }
        return List.copyOf(targets);
    }

    static Set<String> extraEnchantable(ContentFile file) {
        Objects.requireNonNull(file, "file");
        Set<String> upper = new LinkedHashSet<>();
        for (String material : file.strings(EXTRA_ENCHANTABLE)) {
            upper.add(material.trim().toUpperCase(Locale.ROOT));
        }
        return Set.copyOf(upper);
    }

    private static Target one(String id, ContentFile block) {
        List<String> written = block.strings(SLOTS);
        if (written.isEmpty()) {
            throw block.fail(SLOTS, "names no equipment slot, so nothing would ever know when to fire");
        }
        Set<SlotGroup> slots = new LinkedHashSet<>();
        for (String slot : written) {
            slots.add(
                    SlotGroup.byId(slot).orElseThrow(() -> block.fail(SLOTS, "does not know the slot '" + slot + "'")));
        }
        return new Target(id, Names.read(block, NAME, id), block.stringSet(ITEMS), slots);
    }

    static Map<String, Set<String>> sets(ContentFile file) {
        Objects.requireNonNull(file, "file");
        if (!file.has(SETS)) {
            return Map.of();
        }
        ContentFile block = file.block(SETS);
        Map<String, List<String>> written = new java.util.LinkedHashMap<>();
        for (String id : block.keys()) {
            written.put(id.trim().toLowerCase(Locale.ROOT), block.strings(id));
        }
        Map<String, Set<String>> plain = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : written.entrySet()) {
            plain.put(entry.getKey(), upper(entry.getValue()));
        }
        Map<String, Set<String>> expanded = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : written.entrySet()) {
            expanded.put(entry.getKey(), expand(entry.getValue(), plain));
        }
        return Map.copyOf(expanded);
    }

    static Set<String> expand(Collection<String> written, Map<String, Set<String>> sets) {
        Objects.requireNonNull(written, "written");
        Objects.requireNonNull(sets, "sets");
        Set<String> found = new java.util.LinkedHashSet<>();
        for (String entry : written) {
            String trimmed = entry.trim();
            if (!trimmed.startsWith(SET_PREFIX)) {
                found.add(trimmed.toUpperCase(Locale.ROOT));
                continue;
            }
            Set<String> named = sets.get(trimmed.substring(SET_PREFIX.length()).toLowerCase(Locale.ROOT));
            if (named == null) {
                found.add(trimmed.toUpperCase(Locale.ROOT));
                continue;
            }
            found.addAll(named);
        }
        return Set.copyOf(found);
    }

    private static Set<String> upper(Collection<String> written) {
        Set<String> found = new java.util.LinkedHashSet<>();
        for (String entry : written) {
            found.add(entry.trim().toUpperCase(Locale.ROOT));
        }
        return Set.copyOf(found);
    }
}
