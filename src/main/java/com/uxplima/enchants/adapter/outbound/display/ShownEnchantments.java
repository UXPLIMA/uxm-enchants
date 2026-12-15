package com.uxplima.enchants.adapter.outbound.display;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.application.port.ContentSource;
import com.uxplima.enchants.application.port.EnchantPermissions;
import com.uxplima.enchants.application.port.PlayerPreferences;
import com.uxplima.enchants.domain.CustomEnchantment;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.uxmlib.packet.item.ItemView;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;

public final class ShownEnchantments implements ItemView, Listener {

    private final ItemDisplay display;
    private final Function<UUID, Optional<Locale>> languageOf;
    private final PlayerPreferences preferences;
    private final EnchantPermissions permissions;
    private final ContentSource content;
    private final Supplier<PluginSettings.Snapshot> settings;
    private final Scheduler scheduler;
    private final Server server;

    private final Map<UUID, Viewer> viewers = new ConcurrentHashMap<>();

    public ShownEnchantments(
            ItemDisplay display,
            Function<UUID, Optional<Locale>> languageOf,
            PlayerPreferences preferences,
            EnchantPermissions permissions,
            ContentSource content,
            Supplier<PluginSettings.Snapshot> settings,
            Scheduler scheduler,
            Server server) {
        this.display = Objects.requireNonNull(display, "display");
        this.languageOf = Objects.requireNonNull(languageOf, "languageOf");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.content = Objects.requireNonNull(content, "content");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.server = Objects.requireNonNull(server, "server");
    }

    private record Viewer(boolean descriptions, Set<EnchantmentId> usable) {}

    @Override
    public ItemStack shownTo(UUID viewer, ItemStack real) {
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(real, "real");
        @Nullable Viewer snapshot = viewers.get(viewer);
        Optional<Locale> language = languageOf.apply(viewer);
        if (snapshot == null || language.isEmpty()) {
            return real;
        }
        return display.decorate(
                real,
                language.get(),
                snapshot.descriptions(),
                settings.get().display(),
                settings.get().books(),
                snapshot.usable()::contains);
    }

    public void refresh(Player player) {
        Objects.requireNonNull(player, "player");
        viewers.put(player.getUniqueId(), snapshot(player));
        player.updateInventory();
    }

    public void refresh(UUID player) {
        Objects.requireNonNull(player, "player");
        @Nullable Player online = server.getPlayer(player);
        if (online != null) {
            scheduler.entity(online, () -> refresh(online));
        }
    }

    public void refreshEveryone() {
        for (Player online : server.getOnlinePlayers()) {
            scheduler.entity(online, () -> refresh(online));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void snapshotOnJoin(PlayerJoinEvent event) {
        refresh(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void forgetOnQuit(PlayerQuitEvent event) {
        viewers.remove(event.getPlayer().getUniqueId());
    }

    private Viewer snapshot(Player player) {
        UUID id = player.getUniqueId();
        Set<EnchantmentId> usable = new LinkedHashSet<>();
        for (CustomEnchantment enchantment : content.catalogue().sorted()) {
            if (permissions.mayUse(id, enchantment)) {
                usable.add(enchantment.id());
            }
        }
        return new Viewer(preferences.descriptionsOn(id), Set.copyOf(usable));
    }
}
