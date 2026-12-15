package com.uxplima.enchants.adapter.outbound.content;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.effect.EffectCatalogue;
import com.uxplima.enchants.domain.effect.Trigger;

final class Enchantments {

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String RARITY = "rarity";
    private static final String TYPE = "type";
    private static final String TARGETS = "targets";
    private static final String ANVIL_ITEMS = "anvil-items";
    private static final String TABLE_ITEMS = "table-items";
    private static final String MAX_LEVEL = "max-level";
    private static final String CONFLICTS = "conflicts";
    private static final String REQUIRED = "required";
    private static final String REMOVED = "removed";
    private static final String PERMISSION = "permission";
    private static final String TRIGGER = "trigger";
    private static final String OBTAINING = "obtaining";
    private static final String NUMBERS = "numbers";
    private static final String OVERPOWER_MAX = "overpower-max";
    private static final String EXCLUSIVE = "exclusive-groups";

    private static final java.util.Set<AcquisitionRoute> ORIGINAL_ROUTES = java.util.EnumSet.of(
            AcquisitionRoute.TABLE, AcquisitionRoute.VILLAGER, AcquisitionRoute.LOOT, AcquisitionRoute.ANVIL);

    private Enchantments() {}

    static CustomEnchantment read(ContentFile file, String fileId, EffectCatalogue catalogue, String permissionPrefix) {
        return read(file, fileId, catalogue, permissionPrefix, Map.of(), Map.of());
    }

    static CustomEnchantment read(
            ContentFile file,
            String fileId,
            EffectCatalogue catalogue,
            String permissionPrefix,
            Map<String, java.util.Set<String>> sets,
            Map<String, java.util.Set<String>> targetItems) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(fileId, "fileId");
        Objects.requireNonNull(catalogue, "catalogue");
        Objects.requireNonNull(permissionPrefix, "permissionPrefix");

        EnchantmentId id = identifier(file, fileId);
        ContentFile obtaining = file.has(OBTAINING) ? file.block(OBTAINING) : file;
        try {
            return new CustomEnchantment(
                    id,
                    Names.read(file, NAME, id.value()),
                    Names.read(file, DESCRIPTION, ""),
                    file.string(RARITY),
                    file.string(TYPE),
                    file.strings(TARGETS),
                    itemsFor(file, ANVIL_ITEMS, file.strings(TARGETS), sets, targetItems),
                    itemsFor(file, TABLE_ITEMS, file.strings(TARGETS), sets, targetItems),
                    file.integer(MAX_LEVEL, 1),
                    ids(file, CONFLICTS),
                    foreignIds(file, CONFLICTS),
                    ids(file, REQUIRED),
                    ids(file, REMOVED),
                    file.string(PERMISSION, permissionPrefix + id.value()),
                    trigger(file),
                    Effects.read(file, catalogue),
                    numbers(file),
                    routes(obtaining),
                    file.integer(OVERPOWER_MAX, file.integer(MAX_LEVEL, 1)),
                    file.stringSet(EXCLUSIVE));
        } catch (IllegalArgumentException refused) {
            throw file.fail(MAX_LEVEL, refused.getMessage() == null ? "is not an enchantment" : refused.getMessage());
        }
    }

    private static Map<String, String> numbers(ContentFile file) {
        if (!file.has(NUMBERS)) {
            return Map.of();
        }
        ContentFile block = file.block(NUMBERS);
        Map<String, String> written = new java.util.LinkedHashMap<>();
        for (String key : block.keys()) {
            written.put(key, block.string(key));
        }
        return Map.copyOf(written);
    }

    private static java.util.Set<AcquisitionRoute> routes(ContentFile obtaining) {
        java.util.Set<AcquisitionRoute> found = new java.util.LinkedHashSet<>();
        for (AcquisitionRoute route : AcquisitionRoute.values()) {
            if (obtaining.flag(route.id(), ORIGINAL_ROUTES.contains(route))) {
                found.add(route);
            }
        }
        return found;
    }

    private static java.util.Set<String> itemsFor(
            ContentFile file,
            String path,
            java.util.List<String> targets,
            Map<String, java.util.Set<String>> sets,
            Map<String, java.util.Set<String>> targetItems) {
        java.util.List<String> written = file.has(path) ? file.strings(path) : java.util.List.of();
        if (!written.isEmpty()) {
            return Targets.expand(written, sets);
        }
        java.util.Set<String> found = new java.util.LinkedHashSet<>();
        for (String target : targets) {
            found.addAll(targetItems.getOrDefault(target, java.util.Set.of()));
        }
        return java.util.Set.copyOf(found);
    }

    private static EnchantmentId identifier(ContentFile file, String fileId) {
        String written = file.string(ID, fileId);
        try {
            return EnchantmentId.of(written);
        } catch (IllegalArgumentException refused) {
            throw file.fail(ID, refused.getMessage() == null ? "is not an id" : refused.getMessage());
        }
    }

    private static Trigger trigger(ContentFile file) {
        String written = file.string(TRIGGER);
        return Trigger.byId(written)
                .orElseThrow(
                        () -> file.fail(TRIGGER, "names '" + written + "', and no trigger of ours is called that"));
    }

    private static Set<EnchantmentId> ids(ContentFile file, String path) {
        Set<EnchantmentId> found = new LinkedHashSet<>();
        for (String written : file.strings(path)) {
            if (isForeign(written)) {
                continue;
            }
            try {
                found.add(EnchantmentId.of(written));
            } catch (IllegalArgumentException refused) {
                throw file.fail(path, "names '" + written + "', which is not an enchantment id");
            }
        }
        return Set.copyOf(found);
    }

    private static Set<String> foreignIds(ContentFile file, String path) {
        Set<String> found = new LinkedHashSet<>();
        for (String written : file.strings(path)) {
            if (isForeign(written)) {
                found.add(written.trim().toLowerCase(java.util.Locale.ROOT));
            }
        }
        return Set.copyOf(found);
    }

    private static boolean isForeign(String written) {
        return written.indexOf(':') >= 0;
    }

    static List<EnchantmentId> referenced(CustomEnchantment enchantment) {
        Objects.requireNonNull(enchantment, "enchantment");
        Set<EnchantmentId> all = new LinkedHashSet<>(enchantment.conflicts());
        all.addAll(enchantment.required());
        all.addAll(enchantment.removed());
        return List.copyOf(all);
    }
}
