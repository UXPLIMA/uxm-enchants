package com.uxplima.enchants.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Catalogue {

    private final Map<EnchantmentId, CustomEnchantment> enchantments;
    private final Map<String, Rarity> rarities;
    private final Map<String, EnchantType> types;
    private final Map<String, Target> targets;
    private final Map<String, VanillaDisplay> vanilla;

    public Catalogue(
            List<CustomEnchantment> enchantments,
            List<Rarity> rarities,
            List<EnchantType> types,
            List<Target> targets) {
        this(enchantments, rarities, types, targets, List.of());
    }

    public Catalogue(
            List<CustomEnchantment> enchantments,
            List<Rarity> rarities,
            List<EnchantType> types,
            List<Target> targets,
            List<VanillaDisplay> vanilla) {
        Objects.requireNonNull(enchantments, "enchantments");
        this.vanilla = index(vanilla, VanillaDisplay::key);
        this.rarities = index(rarities, Rarity::id);
        this.types = index(types, EnchantType::id);
        this.targets = index(targets, Target::id);
        Map<EnchantmentId, CustomEnchantment> byId = new LinkedHashMap<>();
        for (CustomEnchantment enchantment : enchantments) {
            byId.put(enchantment.id(), enchantment);
        }
        this.enchantments = Map.copyOf(byId);
    }

    public static Catalogue empty() {
        return new Catalogue(List.of(), List.of(), List.of(), List.of());
    }

    private static <T> Map<String, T> index(List<T> values, java.util.function.Function<T, String> key) {
        Map<String, T> byId = new LinkedHashMap<>();
        for (T value : values) {
            byId.put(key.apply(value), value);
        }
        return Map.copyOf(byId);
    }

    public VanillaDisplay vanilla(String key) {
        VanillaDisplay written = vanilla.get(VanillaDisplay.normalise(key));
        return written == null ? VanillaDisplay.ofKey(key) : written;
    }

    public List<VanillaDisplay> vanillaWritten() {
        return List.copyOf(vanilla.values());
    }

    public Optional<CustomEnchantment> enchantment(EnchantmentId id) {
        return id == null ? Optional.empty() : Optional.ofNullable(enchantments.get(id));
    }

    public Optional<Rarity> rarity(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(rarities.get(id.toLowerCase(Locale.ROOT)));
    }

    public Optional<EnchantType> type(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(types.get(id.toLowerCase(Locale.ROOT)));
    }

    public Optional<Target> target(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(targets.get(id.toLowerCase(Locale.ROOT)));
    }

    public Optional<Rarity> rarityOf(CustomEnchantment enchantment) {
        return rarity(enchantment.rarityId());
    }

    public Optional<EnchantType> typeOf(CustomEnchantment enchantment) {
        return type(enchantment.typeId());
    }

    public List<CustomEnchantment> sorted() {
        List<CustomEnchantment> all = new ArrayList<>(enchantments.values());
        all.sort(Comparator.comparingInt((CustomEnchantment enchantment) ->
                        typeOf(enchantment).map(EnchantType::order).orElse(Integer.MAX_VALUE))
                .thenComparingInt(
                        enchantment -> rarityOf(enchantment).map(Rarity::order).orElse(Integer.MAX_VALUE))
                .thenComparing(enchantment -> enchantment.id().value()));
        return List.copyOf(all);
    }

    public List<CustomEnchantment> forAnvilItem(String material) {
        Objects.requireNonNull(material, "material");
        return sorted().stream()
                .filter(enchantment -> enchantment.anvilAccepts(material))
                .toList();
    }

    public List<CustomEnchantment> forTableItem(String material) {
        Objects.requireNonNull(material, "material");
        return sorted().stream()
                .filter(CustomEnchantment::tableEnabled)
                .filter(enchantment -> enchantment.tableOffers(material))
                .toList();
    }

    public List<CustomEnchantment> ofRarity(String rarityId) {
        String wanted = rarityId == null ? "" : rarityId.toLowerCase(Locale.ROOT);
        return sorted().stream()
                .filter(enchantment -> enchantment.rarityId().equals(wanted))
                .toList();
    }

    public List<CustomEnchantment> ofType(String typeId) {
        String wanted = typeId == null ? "" : typeId.toLowerCase(Locale.ROOT);
        return sorted().stream()
                .filter(enchantment -> enchantment.typeId().equals(wanted))
                .toList();
    }

    public List<Rarity> rarities() {
        List<Rarity> all = new ArrayList<>(rarities.values());
        all.sort(Comparator.comparingInt(Rarity::order).thenComparing(Rarity::id));
        return List.copyOf(all);
    }

    public List<EnchantType> types() {
        List<EnchantType> all = new ArrayList<>(types.values());
        all.sort(Comparator.comparingInt(EnchantType::order).thenComparing(EnchantType::id));
        return List.copyOf(all);
    }

    public List<Target> targets() {
        return List.copyOf(targets.values());
    }

    public int size() {
        return enchantments.size();
    }
}
