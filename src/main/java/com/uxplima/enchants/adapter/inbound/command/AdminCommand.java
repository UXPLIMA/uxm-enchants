package com.uxplima.enchants.adapter.inbound.command;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.inbound.EnchantmentText;
import com.uxplima.enchants.adapter.inbound.ItemNames;
import com.uxplima.enchants.adapter.inbound.gui.EnchantmentEditor;
import com.uxplima.enchants.adapter.outbound.EnchantmentImport;
import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.content.ContentException;
import com.uxplima.enchants.adapter.outbound.content.ContentLibrary;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.EnchantmentBooks;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.RemoveEnchantment;
import com.uxplima.enchants.application.message.Keys;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.content.ContentNames;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

@FromConfig(value = AdminCommand.KEY, fallbackName = "uxmenchants", description = "Administer the plugin")
public final class AdminCommand {

    public static final String KEY = "uxmenchants";

    private static final long REPORT_DELAY_MS = 1_000L;

    @Nullable private final EnchantmentEditor editor;

    private final PluginSettings settings;
    private final ContentLibrary content;
    private final ContentSource catalogue;
    private final EnchantedItems items;
    private final EnchantmentBooks books;
    private final ApplyEnchantment apply;
    private final RemoveEnchantment remove;
    private final EnchantmentImport imports;
    private final Scheduler scheduler;
    private final Messages messages;
    private final EnchantmentText text;
    private final RefusalText refusals;
    private final Server server;
    private final RandomGenerator random;
    private final String version;

    private final Supplier<List<HealthCheck>> health;

    public AdminCommand(
            PluginSettings settings,
            ContentLibrary content,
            EnchantedItems items,
            EnchantmentBooks books,
            ApplyEnchantment apply,
            RemoveEnchantment remove,
            EnchantmentImport imports,
            Scheduler scheduler,
            Messages messages,
            EnchantmentText text,
            String limitCommand,
            Server server,
            RandomGenerator random,
            String version,
            Supplier<List<HealthCheck>> health,
            @Nullable EnchantmentEditor editor) {
        this.editor = editor;
        this.health = Objects.requireNonNull(health, "health");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.content = Objects.requireNonNull(content, "content");
        this.catalogue = content;
        this.items = Objects.requireNonNull(items, "items");
        this.books = Objects.requireNonNull(books, "books");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.remove = Objects.requireNonNull(remove, "remove");
        this.imports = Objects.requireNonNull(imports, "imports");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.text = Objects.requireNonNull(text, "text");
        this.refusals = new RefusalText(messages, text, content, limitCommand);
        this.server = Objects.requireNonNull(server, "server");
        this.random = Objects.requireNonNull(random, "random");
        this.version = Objects.requireNonNull(version, "version");
    }

    @Subcommand("")
    @Permission("uxmenchants.admin.version")
    public void root(Sender sender) {
        messages.send(sender.bukkit(), Keys.USAGE);
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Read the version this server runs")
    @Permission("uxmenchants.admin.version")
    public void version(Sender sender) {
        messages.send(sender.bukkit(), Keys.VERSION, Text.placeholder("version", version));
    }

    @FromConfig(
            value = "doctor",
            fallbackName = "doctor",
            description = "Say how this plugin is, in one line per thing that can be wrong")
    @Permission("uxmenchants.admin.doctor")
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.placeholder("check", entry.name()),
                    Text.placeholder("said", entry.result().message()));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }

    @FromConfig(value = "editor", fallbackName = "editor", description = "Open the in game editor")
    @Permission("uxmenchants.admin.editor")
    @PlayerOnly
    public void editor(Sender sender) {
        if (editor == null) {
            messages.send(sender.bukkit(), Keys.EDITOR_OFF);
            return;
        }
        editor.open(player(sender));
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Read the configuration and the content again")
    @Permission("uxmenchants.admin.reload")
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            settings.reload();
            content.reload();
        } catch (ContentException broken) {
            String reason = broken.getMessage();
            messages.send(
                    sender.bukkit(),
                    Keys.CONTENT_BROKEN,
                    Text.placeholder("reason", reason == null ? broken.file() : reason));
            return;
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(
            value = "apply",
            fallbackName = "apply",
            description = "Put an enchantment on the item in the sender's hand")
    @Permission("uxmenchants.admin.apply")
    @PlayerOnly
    public void applyToHeld(
            Sender sender,
            @Arg("enchantment") @SuggestUsing(EnchantmentSuggestions.ENCHANTMENTS) String name,
            @Arg(value = "level", optional = true, def = "1", min = 1) int level) {
        Player player = (Player) sender.bukkit();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.isEmpty()) {
            messages.send(player, Keys.HOLD_AN_ITEM);
            return;
        }
        Optional<CustomEnchantment> found = lookUp(name);
        if (found.isEmpty()) {
            messages.send(player, Keys.ENCHANT_UNKNOWN, Text.placeholder("name", name));
            return;
        }
        report(player, held, found.get(), level);
    }

    @FromConfig(
            value = "remove",
            fallbackName = "remove",
            description = "Take an enchantment off the item in the sender's hand")
    @Permission("uxmenchants.admin.remove")
    @PlayerOnly
    public void removeFromHeld(
            Sender sender, @Arg("enchantment") @SuggestUsing(EnchantmentSuggestions.ENCHANTMENTS) String name) {
        Player player = (Player) sender.bukkit();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.isEmpty()) {
            messages.send(player, Keys.HOLD_AN_ITEM);
            return;
        }
        Optional<CustomEnchantment> found = lookUp(name);
        if (found.isEmpty()) {
            messages.send(player, Keys.ENCHANT_UNKNOWN, Text.placeholder("name", name));
            return;
        }
        remove.run(items.read(held), found.get().id())
                .ifPresentOrElse(
                        event -> {
                            items.write(held, event.result());
                            messages.send(player, Keys.ENCHANT_REMOVED, text.name(player, found.get()));
                        },
                        () -> messages.send(player, Keys.ENCHANT_NOT_ON_ITEM, text.name(player, found.get())));
    }

    @FromConfig(value = "give", fallbackName = "give", description = "Give a book of one enchantment")
    @Permission("uxmenchants.admin.give")
    public void give(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String playerName,
            @Arg("enchantment") @SuggestUsing(EnchantmentSuggestions.ENCHANTMENTS) String name,
            @Arg(value = "level", optional = true, def = "1", min = 1) int level) {
        Player target = server.getPlayerExact(playerName);
        if (target == null) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_PLAYER, Text.placeholder("name", playerName));
            return;
        }
        Optional<CustomEnchantment> found = lookUp(name);
        if (found.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ENCHANT_UNKNOWN, Text.placeholder("name", name));
            return;
        }
        handOver(sender, target, found.get(), Math.min(level, found.get().maximumLevel()));
    }

    @FromConfig(
            value = "giverandom",
            fallbackName = "giverandom",
            description = "Give a random book, drawn from one rarity or one type, between two levels")
    @Permission("uxmenchants.admin.give")
    public void giveRandom(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String playerName,
            @Arg("group") @SuggestUsing(EnchantmentSuggestions.GROUPS) String group,
            @Arg(value = "minimum-level", optional = true, def = "1", min = 1) int minimumLevel,
            @Arg(value = "maximum-level", optional = true, def = "1", min = 1) int maximumLevel) {
        Player target = server.getPlayerExact(playerName);
        if (target == null) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_PLAYER, Text.placeholder("name", playerName));
            return;
        }
        List<CustomEnchantment> pool = poolOf(group);
        if (pool.isEmpty()) {
            messages.send(sender.bukkit(), Keys.BOOK_NONE_MATCHED);
            return;
        }
        CustomEnchantment chosen = pool.get(random.nextInt(pool.size()));
        int lowest = Math.min(minimumLevel, maximumLevel);
        int highest = Math.max(minimumLevel, maximumLevel);
        int level = chosen.clampLevel(lowest + random.nextInt(highest - lowest + 1));
        handOver(sender, target, chosen, level);
    }

    private List<CustomEnchantment> poolOf(String group) {
        List<CustomEnchantment> byRarity = catalogue.catalogue().ofRarity(group);
        return byRarity.isEmpty() ? catalogue.catalogue().ofType(group) : byRarity;
    }

    private void handOver(Sender sender, Player target, CustomEnchantment enchantment, int level) {
        ItemStack book = books.create(enchantment.id(), level);
        if (!target.getInventory().addItem(book).isEmpty()) {
            target.getWorld().dropItemNaturally(target.getLocation(), book);
            messages.send(sender.bukkit(), Keys.BOOK_INVENTORY_FULL);
        }
        messages.send(
                sender.bukkit(),
                Keys.BOOK_GIVEN,
                Text.placeholder("player", target.getName()),
                text.name(target, enchantment),
                EnchantmentText.level(level));
    }

    @FromConfig(value = "export", fallbackName = "export", description = "What the held item carries")
    @Permission("uxmenchants.admin.export")
    @PlayerOnly
    public void export(Sender sender) {
        Player player = (Player) sender.bukkit();
        ItemStack held = player.getInventory().getItemInMainHand();
        EnchantmentSet set = held.isEmpty() ? EnchantmentSet.empty() : items.read(held);
        if (set.isEmpty()) {
            messages.send(player, Keys.EXPORT_EMPTY);
            return;
        }
        messages.send(player, Keys.EXPORT_HEADER);
        for (EnchantmentId id : set.ids()) {
            messages.send(
                    player,
                    Keys.EXPORT_LINE,
                    Text.placeholder("line", id.value() + " = " + set.level(id).orElseThrow()));
        }
    }

    @FromConfig(
            value = "strip",
            fallbackName = "strip",
            description = "Take every enchantment of ours off the inventory of every player who is in one world")
    @Permission("uxmenchants.admin.strip")
    public void strip(Sender sender, @Arg("world") String worldName) {
        World world = server.getWorld(worldName);
        if (world == null) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_WORLD, Text.placeholder("name", worldName));
            return;
        }
        messages.send(sender.bukkit(), Keys.STRIP_STARTED, Text.placeholder("world", world.getName()));
        AtomicInteger cleaned = new AtomicInteger();
        for (Player player : world.getPlayers()) {
            scheduler.entity(player, () -> cleaned.addAndGet(stripInventoryOf(player)));
        }
        scheduler.globalLater(
                Duration.ofMillis(REPORT_DELAY_MS),
                () -> messages.send(
                        sender.bukkit(),
                        Keys.STRIP_DONE,
                        Text.placeholder("count", String.valueOf(cleaned.get())),
                        Text.placeholder("world", world.getName())));
    }

    @FromConfig(
            value = "import",
            fallbackName = "import",
            description = "Bring what another product left on players' items across to ours")
    @Permission("uxmenchants.admin.import")
    public void bringAcross(Sender sender, @Arg("product") String product) {
        if (!EnchantmentImport.knows(product)) {
            messages.send(
                    sender.bukkit(),
                    Keys.IMPORT_UNKNOWN,
                    Text.placeholder("product", product),
                    Text.placeholder("known", String.join(", ", EnchantmentImport.KNOWN)));
            return;
        }
        messages.send(sender.bukkit(), Keys.IMPORT_STARTED, Text.placeholder("product", product));
        AtomicInteger brought = new AtomicInteger();
        for (Player online : server.getOnlinePlayers()) {
            scheduler.entity(online, () -> brought.addAndGet(bringAcross(online, product)));
        }
        scheduler.globalLater(
                Duration.ofMillis(REPORT_DELAY_MS),
                () -> messages.send(
                        sender.bukkit(), Keys.IMPORT_DONE, Text.placeholder("count", String.valueOf(brought.get()))));
    }

    private int bringAcross(Player player, String product) {
        int brought = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && !item.isEmpty()) {
                brought += imports.read(item, product);
            }
        }
        return brought;
    }

    private int stripInventoryOf(Player player) {
        int cleaned = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && !item.isEmpty() && items.carriesAny(item)) {
                items.strip(item);
                cleaned++;
            }
        }
        return cleaned;
    }

    private void report(Player player, ItemStack held, CustomEnchantment enchantment, int level) {
        ApplyEnchantment.Result outcome = apply.run(
                player.getUniqueId(),
                ContentNames.upperOf(held),
                items.read(held),
                enchantment.id(),
                level,
                AcquisitionRoute.ANVIL);
        if (outcome instanceof ApplyEnchantment.Result.Applied applied) {
            items.write(held, applied.event().result());
            messages.send(player, Keys.ENCHANT_APPLIED, text.name(player, enchantment), EnchantmentText.level(level));
            return;
        }
        refusals.say(player, outcome, ItemNames.of(held.getType()));
    }

    private Optional<CustomEnchantment> lookUp(String name) {
        try {
            return catalogue.catalogue().enchantment(EnchantmentId.of(name));
        } catch (IllegalArgumentException notAnId) {
            return Optional.empty();
        }
    }

    private org.bukkit.entity.Player player(Sender sender) {
        if (sender.bukkit() instanceof org.bukkit.entity.Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
