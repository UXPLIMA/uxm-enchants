package com.uxplima.enchants.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

import org.bukkit.plugin.java.JavaPlugin;

import com.uxplima.enchants.adapter.inbound.EnchantmentText;
import com.uxplima.enchants.adapter.inbound.command.AdminCommand;
import com.uxplima.enchants.adapter.inbound.command.EnchantmentSuggestions;
import com.uxplima.enchants.adapter.inbound.command.EnchantsCommand;
import com.uxplima.enchants.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.enchants.adapter.inbound.gui.EnchantMenus;
import com.uxplima.enchants.adapter.inbound.gui.EnchantmentEditor;
import com.uxplima.enchants.adapter.inbound.gui.MenuWords;
import com.uxplima.enchants.adapter.inbound.gui.Windows;
import com.uxplima.enchants.adapter.inbound.listener.AnvilListener;
import com.uxplima.enchants.adapter.inbound.listener.BookDropListener;
import com.uxplima.enchants.adapter.inbound.listener.EnchantingTableListener;
import com.uxplima.enchants.adapter.inbound.listener.Firing;
import com.uxplima.enchants.adapter.inbound.listener.GrindstoneListener;
import com.uxplima.enchants.adapter.inbound.listener.LanguageListener;
import com.uxplima.enchants.adapter.inbound.listener.LootListener;
import com.uxplima.enchants.adapter.inbound.listener.TriggerListener;
import com.uxplima.enchants.adapter.inbound.listener.VillagerListener;
import com.uxplima.enchants.adapter.inbound.listener.WielderShield;
import com.uxplima.enchants.adapter.inbound.listener.WorldLootListener;
import com.uxplima.enchants.adapter.outbound.BukkitPermissions;
import com.uxplima.enchants.adapter.outbound.EnchantPlaceholders;
import com.uxplima.enchants.adapter.outbound.EnchantmentImport;
import com.uxplima.enchants.adapter.outbound.PluginHealth;
import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.SeamClaimAccess;
import com.uxplima.enchants.adapter.outbound.SqlPlayerPreferences;
import com.uxplima.enchants.adapter.outbound.content.ContentException;
import com.uxplima.enchants.adapter.outbound.content.ContentLibrary;
import com.uxplima.enchants.adapter.outbound.content.ContentLines;
import com.uxplima.enchants.adapter.outbound.content.EnchantmentWriter;
import com.uxplima.enchants.adapter.outbound.display.EnchantmentLore;
import com.uxplima.enchants.adapter.outbound.display.ItemDisplay;
import com.uxplima.enchants.adapter.outbound.display.ShownEnchantments;
import com.uxplima.enchants.adapter.outbound.effect.BlockBreakTreaty;
import com.uxplima.enchants.adapter.outbound.effect.BlockGuard;
import com.uxplima.enchants.adapter.outbound.effect.EffectDispatcher;
import com.uxplima.enchants.adapter.outbound.effect.EffectGate;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.EnchantmentBooks;
import com.uxplima.enchants.adapter.outbound.item.ItemCharges;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.CombineItems;
import com.uxplima.enchants.application.ExplainLimit;
import com.uxplima.enchants.application.FireEnchantments;
import com.uxplima.enchants.application.GrindOff;
import com.uxplima.enchants.application.RemoveEnchantment;
import com.uxplima.enchants.application.RollAcquisition;
import com.uxplima.enchants.application.ToggleDescriptions;
import com.uxplima.enchants.application.message.Keys;
import com.uxplima.enchants.application.port.ClaimAccess;
import com.uxplima.enchants.domain.effect.EffectCatalogue;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.claim.ClaimProvider;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.condition.wallet.BridgedWallet;
import com.uxplima.uxmlib.condition.wallet.Economies;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.ContentNames;
import com.uxplima.uxmlib.content.ForeignEnchantments;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.anvil.AnvilInput;
import com.uxplima.uxmlib.gui.input.TextInputInstaller;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.item.ItemConfig;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.providers.IconProviders;
import com.uxplima.uxmlib.menu.render.EditorRenderer;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.menu.spec.MenuSpec;
import com.uxplima.uxmlib.packet.item.ItemViews;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String MESSAGES = "messages";
    private static final String MENUS = "menus";
    private static final String ENCHANTMENTS = "enchantments";

    private static final String THEME_FOLDER = "uxmTheme";

    private static final String ENCHANTMENT_NODE_PREFIX = "uxmenchants.enchantment.";

    private static final int WIKI_ROWS = 6;

    private static final int INFO_ROWS = 3;
    private static final int EDITOR_ROWS = 6;

    private final JavaPlugin plugin;
    private final PluginSettings settings;
    private final ContentLibrary content;

    private @Nullable Styler styler;

    private @Nullable Runnable unpublish;

    private @Nullable Messages messages;
    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;

    private @Nullable AnvilInput anvil;

    private @Nullable EnchantmentEditor editor;

    private @Nullable Runnable uninstallTextInput;
    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable DataSynchronizer sync;

    private @Nullable ClaimProvider claimSeam;

    private @Nullable ForeignEnchantments foreignSeam;

    private boolean placeholdersRegistered;

    private static final Duration LANGUAGE_WATCH = Duration.ofSeconds(1);

    private @Nullable ItemViews itemViews;
    private @Nullable ShownEnchantments shownEnchantments;
    private @Nullable FilePlayerLanguages store;

    private volatile Languages languages;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
        this.content = new ContentLibrary(dataFolder, EffectCatalogue.builtins(), ENCHANTMENT_NODE_PREFIX);
        this.languages = readLanguages();
        ContentLines.use(languages.entries(), settings.current().defaultLocale());
    }

    void wire() {
        ContentHooks.nameItemsInFiles(ContentHooks.customItems(plugin.getServer()));
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        ContentNames.namedBy(
                ContentHooks.customItems(plugin.getServer()),
                ContentHooks.customMobs(plugin.getServer()),
                ContentHooks.customHarvests(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        Messages built = buildMessages();
        this.messages = built;
        settings.afterReload(this::reloadWords);
        Guis.install(plugin, scheduler);
        loadContent();

        Database openDatabase = openDatabase();
        this.database = openDatabase;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                openDatabase,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;

        PluginSettings.ItemData itemData = settings.current().item();
        EnchantedItems items = new EnchantedItems(itemData.namespace(), itemData.key(), itemData.glint());
        ItemCharges charges = new ItemCharges(itemData.namespace(), settings::current);
        EnchantmentBooks books = new EnchantmentBooks(
                itemData.namespace(), "book", org.bukkit.Material.valueOf(itemData.bookMaterial()));

        SqlPlayerPreferences preferences = new SqlPlayerPreferences(
                openDatabase,
                settings.current().storage().table("cooldown"),
                settings.current().storage().table("player"),
                scheduler,
                plugin.getSLF4JLogger(),
                () -> settings.current().display().descriptionsOnByDefault(),
                () -> settings.current().cooldowns().persist(),
                sync);
        BukkitPermissions permissions = new BukkitPermissions(plugin.getServer(), settings::current);

        ExplainLimit limits =
                new ExplainLimit(permissions, () -> settings.current().limit().base());
        ApplyEnchantment apply = new ApplyEnchantment(
                content, permissions, limits, () -> settings.current().anvil().overpowering());
        RemoveEnchantment remove = new RemoveEnchantment();
        CombineItems combine = new CombineItems(apply);
        GrindOff grind = new GrindOff(content);
        RollAcquisition roll = new RollAcquisition(content, permissions);
        FireEnchantments fire = new FireEnchantments(content, permissions, preferences);
        ToggleDescriptions descriptions = new ToggleDescriptions(preferences, this::redrawItems);

        ClaimProvider land = claimProvider();
        this.claimSeam = land;
        ClaimAccess claims = new SeamClaimAccess(land, plugin.getServer());
        BlockBreakTreaty treaty = new BlockBreakTreaty(
                plugin,
                settings.current().treaty().enabled(),
                settings.current().treaty().metadataKey());
        BlockGuard guard = new BlockGuard(settings::current, claims, treaty);
        EffectDispatcher dispatcher = new EffectDispatcher(
                scheduler, EffectCatalogue.builtins(), EffectDispatcher.shipped(guard), Log.of(plugin.getLogger()));

        RandomGenerator random = RandomGenerator.getDefault();
        EffectGate gate = new EffectGate(
                plugin.getServer(),
                scheduler,
                BridgedWallet.ofServer(Economies.vault(), System.getLogger(plugin.getName())),
                Log.of(plugin.getLogger()),
                built,
                styler());
        Firing firing = new Firing(items, charges, fire, dispatcher, gate, settings::current, random);

        EnchantMenus openMenus = buildMenus(dataFolder, scheduler, built);

        ShownEnchantments shown = installDisplay(scheduler, items, preferences, permissions, books, charges);
        this.shownEnchantments = shown;

        registerListeners(
                items,
                charges,
                books,
                apply,
                combine,
                grind,
                roll,
                firing,
                treaty,
                preferences,
                random,
                built,
                scheduler);
        plugin.getServer().getPluginManager().registerEvents(shown, plugin);
        plugin.getServer().getPluginManager().registerEvents(openMenus, plugin);
        registerCommands(
                dataFolder, scheduler, built, items, books, apply, remove, limits, descriptions, openMenus, random);
        registerPlaceholders(items, charges, preferences, limits);
    }

    private ShownEnchantments installDisplay(
            Scheduler scheduler,
            EnchantedItems items,
            SqlPlayerPreferences preferences,
            BukkitPermissions permissions,
            EnchantmentBooks books,
            ItemCharges charges) {
        ItemDisplay itemDisplay = new ItemDisplay(
                items, new EnchantmentLore(content, styler(), charges, this::bookWords), books, content);
        ShownEnchantments shown = new ShownEnchantments(
                itemDisplay,
                this::languageOf,
                preferences,
                permissions,
                content,
                settings::current,
                scheduler,
                plugin.getServer());
        ItemViews views = new ItemViews(plugin, scheduler, shown);
        views.followLanguage(holder -> languageResolver().localeOf(holder).toLanguageTag(), LANGUAGE_WATCH);
        views.install();
        this.itemViews = views;
        settings.afterReload(shown::refreshEveryone);
        return shown;
    }

    private void redrawItems(UUID player) {
        ShownEnchantments shown = shownEnchantments;
        if (shown != null) {
            shown.refresh(player);
        }
    }

    private Optional<Locale> languageOf(UUID viewer) {
        ItemViews views = itemViews;
        return views == null ? Optional.empty() : views.languageOf(viewer).map(Locale::forLanguageTag);
    }

    private void loadContent() {
        try {
            content.reload();
        } catch (ContentException broken) {
            plugin.getSLF4JLogger()
                    .error("The content did not load, so this server has no enchantments: {}", broken.getMessage());
        }
    }

    private EnchantmentEditor buildEditor(
            Path dataFolder,
            Scheduler scheduler,
            Messages built,
            MenuBindings bindings,
            Windows openWindows,
            Menus engine) {
        AnvilInput anvilInput = new AnvilInput(plugin);
        anvilInput.install();
        this.anvil = anvilInput;
        CatalogueWords words = new CatalogueWords(built, styler());
        TextInputInstaller.Installed input = TextInputInstaller.install(
                plugin,
                dataFolder,
                anvilInput,
                words,
                scheduler,
                Log.of(plugin.getLogger()),
                BedrockDetector.forServer(plugin.getServer()),
                BedrockScreen.forServer(plugin.getServer()));
        this.uninstallTextInput = input.uninstall();
        EnchantmentWriter writer = new EnchantmentWriter(
                dataFolder.resolve("enchantments"),
                getClass().getClassLoader(),
                problem -> plugin.getSLF4JLogger().warn("{}", problem));
        return new EnchantmentEditor(
                bindings,
                openWindows,
                engine,
                built,
                styler(),
                content,
                writer,
                input.textInput()::prompt,
                words,
                dataFolder,
                () -> loadContent(),
                scheduler);
    }

    private EnchantMenus buildMenus(Path dataFolder, Scheduler scheduler, Messages built) {
        MenuBindings bindings = new MenuBindings();
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(built, styler()),
                        () -> styler().theme(),
                        bindings.placeholders(),
                        IconProviders.defaults()),
                bindings.conditions());
        EditorRenderer editorRenderer = new EditorRenderer(new CatalogueWords(built, styler()), () -> styler().theme());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .editorRenderer(editorRenderer)
                .openRegistries(bindings.actions(), bindings.conditions())
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;

        Windows openWindows = new Windows(engine, built, dataFolder, Log.of(plugin.getLogger()));
        this.windows = openWindows;
        EnchantMenus openMenus = new EnchantMenus(bindings, content, openWindows, new MenuWords(built));
        this.editor = settings.current().editorEnabled()
                ? buildEditor(dataFolder, scheduler, built, bindings, openWindows, engine)
                : null;
        readWindows();
        for (String unanswered : bindings.validate(openWindows.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }
        for (MenuSpec spec : openWindows.specs()) {
            for (String button : Windows.overwritten(spec)) {
                plugin.getSLF4JLogger()
                        .warn("'{}' sits in a slot the list is paged through, so a page turn writes over it.", button);
            }
        }
        return openMenus;
    }

    private void readWindows() {
        Windows open = windows;
        if (open == null) {
            return;
        }
        open.read(EnchantMenus.WIKI, WIKI_ROWS);
        open.read(EnchantMenus.GROUPED, WIKI_ROWS);
        open.read(EnchantMenus.INFO, INFO_ROWS);
        open.read(EnchantmentEditor.MENU, EDITOR_ROWS);
    }

    private void registerListeners(
            EnchantedItems items,
            ItemCharges charges,
            EnchantmentBooks books,
            ApplyEnchantment apply,
            CombineItems combine,
            GrindOff grind,
            RollAcquisition roll,
            Firing firing,
            BlockBreakTreaty treaty,
            SqlPlayerPreferences preferences,
            RandomGenerator random,
            Messages words,
            Scheduler scheduler) {
        var events = plugin.getServer().getPluginManager();
        ForeignEnchantments foreign = ContentHooks.foreignEnchantments(plugin.getServer());
        this.foreignSeam = foreign;
        events.registerEvents(preferences, plugin);
        events.registerEvents(new LanguageListener(languageResolver()), plugin);
        events.registerEvents(new TriggerListener(firing, treaty), plugin);
        events.registerEvents(new WielderShield(), plugin);
        events.registerEvents(
                new AnvilListener(items, charges, books, foreign, apply, combine, settings::current), plugin);
        events.registerEvents(new BookDropListener(items, books, foreign, apply, words, settings::current), plugin);
        events.registerEvents(new GrindstoneListener(items, grind, settings::current), plugin);
        events.registerEvents(
                new EnchantingTableListener(items, content, roll, apply, settings::current, random, foreign, scheduler),
                plugin);
        events.registerEvents(new VillagerListener(books, roll, settings::current, random), plugin);
        events.registerEvents(new LootListener(items, roll, apply, settings::current, random), plugin);
        events.registerEvents(new WorldLootListener(items, roll, apply, settings::current, random), plugin);
    }

    private void registerPlaceholders(
            EnchantedItems items, ItemCharges charges, SqlPlayerPreferences preferences, ExplainLimit limits) {
        this.unpublish = PlaceholderExpansions.registered(
                        EnchantPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry()
                                .fallback(new EnchantPlaceholders(
                                        content, items, charges, preferences, limits, settings::current)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersRegistered = unpublish != null;
    }

    private List<HealthCheck> healthChecks() {
        Windows drawn = this.windows;
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        ClaimProvider land = this.claimSeam;
        ForeignEnchantments others = this.foreignSeam;
        return List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.enchantments(() -> content.catalogue().size()),
                PluginHealth.others(() -> others != null && others.active()),
                PluginHealth.placeholders(() -> placeholdersRegistered),
                PluginHealth.claims(() -> land != null && land.active()),
                PluginHealth.windows(() -> drawn == null ? 0 : drawn.specs().size()));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        takeThePlaceholdersDown();
        ItemConfig.forgetItemSource();
        Operands.forgetEverything();
        ContentNames.forgetEverything();
        takeTheWindowsDown();
        Guis.uninstall();
        saveChoices();
        store = null;
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
            database = null;
        }
    }

    private void takeTheWindowsDown() {
        if (uninstallTextInput != null) {
            uninstallTextInput.run();
            uninstallTextInput = null;
        }
        if (anvil != null) {
            anvil.uninstall();
            anvil = null;
        }
        editor = null;
        if (itemViews != null) {
            itemViews.uninstall();
            itemViews = null;
        }
        shownEnchantments = null;
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            Messages built,
            EnchantedItems items,
            EnchantmentBooks books,
            ApplyEnchantment apply,
            RemoveEnchantment remove,
            ExplainLimit limits,
            ToggleDescriptions descriptions,
            EnchantMenus openMenus,
            RandomGenerator random) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        LanguageChoices choices = new LanguageChoices(
                this::foundLocales, languageResolver(), settings.current().language());
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(built))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(choices))
                .suggestions(EnchantmentSuggestions.ENCHANTMENTS, EnchantmentSuggestions.enchantments(content))
                .suggestions(EnchantmentSuggestions.GROUPS, EnchantmentSuggestions.groups(content));

        EnchantmentText text = new EnchantmentText(built);
        String limitCommand =
                "/" + commands.entryOf(EnchantsCommand.KEY, EnchantsCommand.KEY).name() + " limit";

        if (commands.isEnabled(EnchantsCommand.KEY, EnchantsCommand.KEY)) {
            AnnotatedCommands.register(
                    plugin,
                    new EnchantsCommand(content, openMenus, items, limits, descriptions, built, choices, settings),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, AdminCommand.KEY)) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            settings,
                            content,
                            items,
                            books,
                            apply,
                            remove,
                            new EnchantmentImport(content, items),
                            scheduler,
                            built,
                            text,
                            limitCommand,
                            plugin.getServer(),
                            random,
                            plugin.getPluginMeta().getVersion(),
                            this::healthChecks,
                            editor),
                    resolvers,
                    scheduler);
        }
    }

    private ClaimProvider claimProvider() {
        return com.uxplima.uxmlib.claim.ClaimProviders.detectAll(
                com.uxplima.uxmlib.claim.ClaimProvidersConfig.from(
                        new ClaimSettingsFile(plugin.getDataFolder().toPath().resolve("config.conf")),
                        Log.of(plugin.getLogger())),
                plugin,
                plugin.getServer(),
                Log.of(plugin.getLogger()));
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate =
                into -> storage.migrate(into, SchemaMigrations.load(getClass().getClassLoader()), "player");
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private LanguageResolver languageResolver() {
        FilePlayerLanguages chosen = store;
        if (chosen == null) {
            chosen = FilePlayerLanguages.loadedFrom(
                    plugin.getDataFolder().toPath().resolve("languages.conf"));
            this.store = chosen;
        }
        FilePlayerLanguages held = chosen;
        return new LanguageResolver(() -> settings.current().language(), held, LanguageServices::registered);
    }

    private Messages buildMessages() {
        reportLanguageProblems();
        return new Messages(styledCatalog(), languageResolver());
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private Set<Locale> foundLocales() {
        return languages.locales();
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                settings.current().defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        for (String problem : languages.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private MessageCatalog styledCatalog() {
        Map<Locale, Map<String, String>> entries = languages.entries();
        return styler().style(
                        languages.catalog(),
                        List.of(Keys.values()),
                        entries,
                        settings.current().defaultLocale());
    }

    private void reloadWords() {
        if (messages == null) {
            return;
        }
        this.languages = readLanguages();
        ContentLines.use(languages.entries(), settings.current().defaultLocale());
        reportLanguageProblems();
        styler().reload(loadTheme());
        messages.reload(styledCatalog());
        readWindows();
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveIfAbsent(dataFolder, "rarities.conf");
        saveIfAbsent(dataFolder, "types.conf");
        saveIfAbsent(dataFolder, "targets.conf");
        saveIfAbsent(dataFolder, "vanilla.conf");
        extractFolder(dataFolder, ENCHANTMENTS);
        extractFolder(dataFolder, MENUS);
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
    }

    private void extractFolder(Path dataFolder, String folder) {
        for (String name : ClasspathFiles.list(getClass().getClassLoader(), folder)) {
            saveIfAbsent(dataFolder, folder + "/" + name);
        }
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }

    private String bookWords(Locale locale, String line) {
        Messages built = messages;
        return built == null ? line : built.expandLine(locale, line);
    }
}
