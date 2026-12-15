package com.uxplima.enchants.adapter.outbound.content;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.Catalogue;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.Target;
import com.uxplima.enchants.domain.VanillaDisplay;
import com.uxplima.enchants.domain.effect.EffectCatalogue;

public final class ContentLibrary implements ContentSource {

    private static final String RARITIES = "rarities.conf";
    private static final String TYPES = "types.conf";
    private static final String TARGETS = "targets.conf";
    private static final String VANILLA = "vanilla.conf";
    private static final String ENCHANTMENTS = "enchantments";
    private static final String SUFFIX = ".conf";

    private final Path folder;
    private final EffectCatalogue effects;
    private final String permissionPrefix;

    private volatile Loaded current = new Loaded(Catalogue.empty(), Set.of());

    public ContentLibrary(Path folder, EffectCatalogue effects, String permissionPrefix) {
        this.folder = Objects.requireNonNull(folder, "folder");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.permissionPrefix = Objects.requireNonNull(permissionPrefix, "permissionPrefix");
    }

    @Override
    public Catalogue catalogue() {
        return current.catalogue();
    }

    public Set<String> extraEnchantableItems() {
        return current.extraEnchantable();
    }

    public void reload() {
        Loaded read = load();
        this.current = read;
    }

    public Loaded load() {
        ContentFile rarities = ContentFile.read(folder.resolve(RARITIES), RARITIES);
        ContentFile types = ContentFile.read(folder.resolve(TYPES), TYPES);
        ContentFile targets = ContentFile.read(folder.resolve(TARGETS), TARGETS);
        Map<String, Set<String>> sets = Targets.sets(targets);
        List<Target> targetList = Targets.read(targets);
        List<CustomEnchantment> enchantments = readEnchantments(sets, itemsOf(targetList, sets));
        Catalogue catalogue = new Catalogue(
                enchantments, Rarities.read(rarities), Types.read(types), Targets.read(targets), readVanilla());
        validate(catalogue);
        return new Loaded(catalogue, Targets.extraEnchantable(targets));
    }

    private List<VanillaDisplay> readVanilla() {
        Path file = folder.resolve(VANILLA);
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        return VanillaEnchantments.read(ContentFile.read(file, VANILLA));
    }

    private static Map<String, Set<String>> itemsOf(List<Target> targets, Map<String, Set<String>> sets) {
        Map<String, Set<String>> byTarget = new java.util.LinkedHashMap<>();
        for (Target target : targets) {
            byTarget.put(target.id(), Targets.expand(target.materials(), sets));
        }
        return Map.copyOf(byTarget);
    }

    private List<CustomEnchantment> readEnchantments(
            Map<String, Set<String>> sets, Map<String, Set<String>> targetItems) {
        Path directory = folder.resolve(ENCHANTMENTS);
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        List<CustomEnchantment> found = new ArrayList<>();
        for (Path file : filesIn(directory)) {
            String name = String.valueOf(file.getFileName());
            String id = name.substring(0, name.length() - SUFFIX.length());
            found.add(Enchantments.read(
                    ContentFile.read(file, ENCHANTMENTS + "/" + name),
                    id,
                    effects,
                    permissionPrefix,
                    sets,
                    targetItems));
        }
        return List.copyOf(found);
    }

    private static List<Path> filesIn(Path directory) {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> String.valueOf(path.getFileName()).endsWith(SUFFIX))
                    .sorted()
                    .toList();
        } catch (IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    private static void validate(Catalogue catalogue) {
        for (CustomEnchantment enchantment : catalogue.sorted()) {
            String where = ENCHANTMENTS + "/" + enchantment.id().value() + SUFFIX;
            if (catalogue.rarity(enchantment.rarityId()).isEmpty()) {
                throw new ContentException(
                        where,
                        0,
                        "rarity",
                        "names '" + enchantment.rarityId() + "', and rarities.conf does not define it");
            }
            if (catalogue.type(enchantment.typeId()).isEmpty()) {
                throw new ContentException(
                        where, 0, "type", "names '" + enchantment.typeId() + "', and types.conf does not define it");
            }
            for (String target : enchantment.targetIds()) {
                if (catalogue.target(target).isEmpty()) {
                    throw new ContentException(
                            where, 0, "targets", "names '" + target + "', and targets.conf does not define it");
                }
            }
            for (EnchantmentId other : Enchantments.referenced(enchantment)) {
                if (catalogue.enchantment(other).isEmpty()) {
                    throw new ContentException(where, 0, "conflicts", "names '" + other + "', and no file defines it");
                }
            }
        }
    }

    public record Loaded(Catalogue catalogue, Set<String> extraEnchantable) {

        public Loaded {
            Objects.requireNonNull(catalogue, "catalogue");
            extraEnchantable = Set.copyOf(extraEnchantable);
        }
    }
}
