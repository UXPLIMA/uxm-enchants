package com.uxplima.enchants.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import com.uxplima.enchants.domain.acquisition.RouteSettings;
import com.uxplima.enchants.domain.effect.MaterialFilter;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings {

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources);
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Duration syncEvery,
            ItemData item,
            Limit limit,
            Acquisition acquisition,
            AnvilRules anvil,
            DragAndDrop dragAndDrop,
            Grindstone grindstone,
            Worlds worlds,
            Display display,
            Books books,
            Charges charges,
            Cooldowns cooldowns,
            Treaty treaty,
            MaterialFilter globalMaterials,
            boolean editorEnabled) {

        public Snapshot(
                LanguageSettings language,
                StorageSettings storage,
                ItemData item,
                Limit limit,
                Acquisition acquisition,
                AnvilRules anvil,
                DragAndDrop dragAndDrop,
                Grindstone grindstone,
                Worlds worlds,
                Display display,
                Books books,
                Charges charges,
                Cooldowns cooldowns,
                Treaty treaty,
                MaterialFilter globalMaterials) {
            this(
                    language,
                    storage,
                    DataSynchronizers.DEFAULT_EVERY,
                    item,
                    limit,
                    acquisition,
                    anvil,
                    dragAndDrop,
                    grindstone,
                    worlds,
                    display,
                    books,
                    charges,
                    cooldowns,
                    treaty,
                    globalMaterials,
                    true);
        }

        public Snapshot(
                LanguageSettings language,
                StorageSettings storage,
                ItemData item,
                Limit limit,
                Acquisition acquisition,
                AnvilRules anvil,
                Grindstone grindstone,
                Worlds worlds,
                Display display,
                Charges charges,
                Cooldowns cooldowns,
                Treaty treaty,
                MaterialFilter globalMaterials) {
            this(
                    language,
                    storage,
                    item,
                    limit,
                    acquisition,
                    anvil,
                    new DragAndDrop(false, 0, false),
                    grindstone,
                    worlds,
                    display,
                    plainBooks(),
                    charges,
                    cooldowns,
                    treaty,
                    globalMaterials);
        }

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(item, "item");
            Objects.requireNonNull(limit, "limit");
            Objects.requireNonNull(acquisition, "acquisition");
            Objects.requireNonNull(anvil, "anvil");
            Objects.requireNonNull(dragAndDrop, "dragAndDrop");
            Objects.requireNonNull(grindstone, "grindstone");
            Objects.requireNonNull(worlds, "worlds");
            Objects.requireNonNull(display, "display");
            Objects.requireNonNull(books, "books");
            Objects.requireNonNull(charges, "charges");
            Objects.requireNonNull(cooldowns, "cooldowns");
            Objects.requireNonNull(treaty, "treaty");
            Objects.requireNonNull(globalMaterials, "globalMaterials");
        }

        public Locale defaultLocale() {
            return language.defaultLocale();
        }
    }

    public record ItemData(String namespace, String key, boolean glint, String bookMaterial) {

        public ItemData {
            Objects.requireNonNull(namespace, "namespace");
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(bookMaterial, "bookMaterial");
        }
    }

    public record Limit(int base, String nodePrefix, int maximumFromNode) {

        public Limit {
            Objects.requireNonNull(nodePrefix, "nodePrefix");
            if (base < 0) {
                throw new IllegalArgumentException("limit.base is not negative, got: " + base);
            }
            if (maximumFromNode < 0) {
                throw new IllegalArgumentException("limit.maximum-from-node is not negative");
            }
        }
    }

    public record Acquisition(
            RouteSettings table,
            RouteSettings villager,
            RouteSettings loot,
            boolean anvil,
            RouteSettings fishing,
            RouteSettings mobDrop,
            RouteSettings raid) {

        public Acquisition(RouteSettings table, RouteSettings villager, RouteSettings loot, boolean anvil) {
            this(table, villager, loot, anvil, RouteSettings.off(), RouteSettings.off(), RouteSettings.off());
        }

        public Acquisition {
            Objects.requireNonNull(table, "table");
            Objects.requireNonNull(villager, "villager");
            Objects.requireNonNull(loot, "loot");
            Objects.requireNonNull(fishing, "fishing");
            Objects.requireNonNull(mobDrop, "mobDrop");
            Objects.requireNonNull(raid, "raid");
        }

        public RouteSettings of(com.uxplima.enchants.domain.AcquisitionRoute route) {
            return switch (route) {
                case TABLE -> table;
                case VILLAGER -> villager;
                case LOOT -> loot;
                case FISHING -> fishing;
                case MOB_DROP -> mobDrop;
                case RAID -> raid;
                case ANVIL -> anvil ? RouteSettings.single() : RouteSettings.off();
            };
        }
    }

    public record DragAndDrop(boolean enabled, int cost, boolean perLevel) {

        public DragAndDrop {
            if (cost < 0) {
                throw new IllegalArgumentException("drag-and-drop.cost is not negative, got: " + cost);
            }
        }

        public int costAt(int level) {
            return perLevel ? cost * Math.max(1, level) : cost;
        }
    }

    public record AnvilRules(
            boolean enabled, boolean vanillaCosts, double costExponent, int baseCost, boolean overpowering) {

        public AnvilRules(boolean enabled, boolean vanillaCosts, double costExponent, int baseCost) {
            this(enabled, vanillaCosts, costExponent, baseCost, false);
        }

        public AnvilRules {
            if (costExponent < 0.0 || Double.isNaN(costExponent)) {
                throw new IllegalArgumentException("anvil.cost-exponent is not negative, got: " + costExponent);
            }
            if (baseCost < 0) {
                throw new IllegalArgumentException("anvil.base-cost is not negative, got: " + baseCost);
            }
        }
    }

    public record Grindstone(boolean enabled) {}

    public record Worlds(boolean whitelist, Set<String> names) {

        public Worlds {
            names = Set.copyOf(names);
        }

        public boolean allows(String world) {
            Objects.requireNonNull(world, "world");
            boolean listed = names.contains(world.toLowerCase(Locale.ROOT));
            return whitelist ? listed : !listed;
        }
    }

    public record Books(String nameFormat, List<String> lore, boolean glow) {

        public Books {
            Objects.requireNonNull(nameFormat, "nameFormat");
            lore = List.copyOf(lore);
        }
    }

    public record Display(
            boolean enabled,
            int descriptionThreshold,
            int wrapWidth,
            int collapseThreshold,
            int collapsePerLine,
            String collapseDelimiter,
            boolean descriptionsOnByDefault,
            String descriptionFormat,
            String notMetFormat,
            List<String> order) {

        public Display {
            Objects.requireNonNull(collapseDelimiter, "collapseDelimiter");
            Objects.requireNonNull(descriptionFormat, "descriptionFormat");
            Objects.requireNonNull(notMetFormat, "notMetFormat");
            order = List.copyOf(order);
            if (descriptionThreshold < 0) {
                throw new IllegalArgumentException("display.description-threshold is not negative");
            }
            if (wrapWidth < 1) {
                throw new IllegalArgumentException("display.wrap-width must be at least 1, got: " + wrapWidth);
            }
            if (collapseThreshold < 0) {
                throw new IllegalArgumentException("display.collapse.threshold is not negative");
            }
            if (collapsePerLine < 1) {
                throw new IllegalArgumentException("display.collapse.per-line must be at least 1");
            }
        }
    }

    public record Charges(
            boolean enabled,
            int maximum,
            int consume,
            int recharge,
            String fuelMaterial,
            com.uxplima.enchants.domain.ChargeBands bands) {

        public Charges(boolean enabled, int maximum, int consume, int recharge, String fuelMaterial) {
            this(enabled, maximum, consume, recharge, fuelMaterial, com.uxplima.enchants.domain.ChargeBands.none());
        }

        public Charges {
            Objects.requireNonNull(fuelMaterial, "fuelMaterial");
            Objects.requireNonNull(bands, "bands");
            if (maximum < 1) {
                throw new IllegalArgumentException("charges.maximum must be at least 1, got: " + maximum);
            }
            if (consume < 1) {
                throw new IllegalArgumentException("charges.consume must be at least 1, got: " + consume);
            }
            if (recharge < 1) {
                throw new IllegalArgumentException("charges.recharge must be at least 1, got: " + recharge);
            }
        }
    }

    public record Cooldowns(boolean persist) {}

    public record Treaty(boolean enabled, String metadataKey) {

        public Treaty {
            Objects.requireNonNull(metadataKey, "metadataKey");
        }
    }

    private final Path file;

    private volatile Snapshot current;

    private final List<Runnable> afterReload = new ArrayList<>();

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        return new Snapshot(
                language(config),
                storage(config),
                DataSynchronizers.every(config, "storage"),
                item(config),
                limit(config),
                acquisition(config),
                anvil(config),
                new DragAndDrop(
                        config.getBoolean("drag-and-drop.enabled", false),
                        Math.max(0, config.getInt("drag-and-drop.cost", 5)),
                        config.getBoolean("drag-and-drop.per-level", true)),
                new Grindstone(config.getBoolean("grindstone.enabled", true)),
                worlds(config),
                display(config),
                books(config),
                charges(config),
                new Cooldowns(config.getBoolean("cooldowns.persist", false)),
                treaty(config),
                globalMaterials(config),
                config.getBoolean("editor.enabled", true));
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static StorageSettings storage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "data.db", "uxmenchants_");
    }

    private static ItemData item(HoconConfig config) {
        return new ItemData(
                config.getString("item.namespace", "uxmenchants"),
                config.getString("item.key", "enchantments"),
                config.getBoolean("item.glint", true),
                config.getString("item.book-material", "ENCHANTED_BOOK"));
    }

    private static Limit limit(HoconConfig config) {
        return new Limit(
                config.getInt("limit.base", 3),
                config.getString("limit.node-prefix", "uxmenchants.limit."),
                config.getInt("limit.maximum-from-node", 32));
    }

    private static Acquisition acquisition(HoconConfig config) {
        return new Acquisition(
                route(config, "acquisition.table"),
                route(config, "acquisition.villager"),
                route(config, "acquisition.loot"),
                config.getBoolean("acquisition.anvil.enabled", true),
                route(config, "acquisition.fishing", false),
                route(config, "acquisition.mob-drops", false),
                route(config, "acquisition.raids", false));
    }

    private static RouteSettings route(HoconConfig config, String path) {
        return route(config, path, true);
    }

    private static RouteSettings route(HoconConfig config, String path, boolean onByDefault) {
        return new RouteSettings(
                config.getBoolean(path + ".enabled", onByDefault),
                config.getInt(path + ".cap", 1),
                Math.max(1.0, config.getDouble(path + ".reduction", 2.0)));
    }

    private static AnvilRules anvil(HoconConfig config) {
        return new AnvilRules(
                config.getBoolean("anvil.enabled", true),
                config.getBoolean("anvil.vanilla-costs", false),
                config.getDouble("anvil.cost-exponent", 1.1),
                config.getInt("anvil.base-cost", 1),
                config.getBoolean("anvil.overpowering", false));
    }

    private static Worlds worlds(HoconConfig config) {
        Set<String> names = new LinkedHashSet<>();
        for (String name : config.getList("worlds.list", String.class)) {
            names.add(name.trim().toLowerCase(Locale.ROOT));
        }
        return new Worlds(config.getString("worlds.mode", "blacklist").equalsIgnoreCase("whitelist"), names);
    }

    public static Books plainBooks() {
        return new Books(ShippedDefaults.read().string("books.name-format"), List.of(), true);
    }

    private static Books books(HoconConfig config) {
        ShippedDefaults shipped = ShippedDefaults.read();
        return new Books(
                config.getString("books.name-format", shipped.string("books.name-format")),
                config.getList("books.lore", String.class),
                config.getBoolean("books.glow", true));
    }

    private static Display display(HoconConfig config) {
        ShippedDefaults shipped = ShippedDefaults.read();
        return new Display(
                config.getBoolean("display.enabled", true),
                config.getInt("display.description-threshold", 4),
                config.getInt("display.wrap-width", 38),
                config.getInt("display.collapse.threshold", 6),
                config.getInt("display.collapse.per-line", 3),
                config.getString("display.collapse.delimiter", ", "),
                config.getBoolean("display.descriptions-on-by-default", true),
                config.getString("display.description-format", shipped.string("display.description-format")),
                config.getString("display.not-met-format", shipped.string("display.not-met-format")),
                order(config));
    }

    private static List<String> order(HoconConfig config) {
        List<String> written = config.getList("display.order", String.class);
        return written.isEmpty() ? List.of("type", "rarity", "name") : written;
    }

    private static Charges charges(HoconConfig config) {
        return new Charges(
                config.getBoolean("charges.enabled", false),
                config.getInt("charges.maximum", 500),
                config.getInt("charges.consume", 1),
                config.getInt("charges.recharge", 50),
                config.getString("charges.fuel-material", "GLOWSTONE_DUST"),
                chargeBands(config));
    }

    private static com.uxplima.enchants.domain.ChargeBands chargeBands(HoconConfig config) {
        List<com.uxplima.enchants.domain.ChargeBands.Band> bands = new ArrayList<>();
        for (org.spongepowered.configurate.ConfigurationNode band :
                config.nodeAt("charges", "bands").childrenList()) {
            String format = band.node("format").getString("");
            if (!format.isBlank()) {
                bands.add(new com.uxplima.enchants.domain.ChargeBands.Band(
                        Math.max(0, Math.min(100, band.node("from").getInt(0))), format));
            }
        }
        return new com.uxplima.enchants.domain.ChargeBands(bands);
    }

    private static Treaty treaty(HoconConfig config) {
        return new Treaty(
                config.getBoolean("block-break-treaty.enabled", true),
                config.getString("block-break-treaty.metadata-key", "blockbreakevent-ignore"));
    }

    private static MaterialFilter globalMaterials(HoconConfig config) {
        return new MaterialFilter(
                Set.copyOf(config.getList("effects.materials.whitelist", String.class)),
                Set.copyOf(config.getList("effects.materials.blacklist", String.class)));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
