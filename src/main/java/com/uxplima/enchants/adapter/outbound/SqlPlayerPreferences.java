package com.uxplima.enchants.adapter.outbound;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.enchants.application.port.PlayerPreferences;
import com.uxplima.enchants.domain.EnchantmentId;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.slf4j.Logger;

public final class SqlPlayerPreferences implements PlayerPreferences, Listener {

    private final String cooldownTable;
    private final String playerTable;
    private final String selectPlayerSql;
    private final String selectCooldownsSql;
    private final String deleteCooldownSql;

    private static final List<String> PLAYER_COLUMNS = List.of("player_id", "descriptions");
    private static final List<String> COOLDOWN_COLUMNS = List.of("player_id", "enchantment", "until_ms");
    private static final List<String> COOLDOWN_KEY = List.of("player_id", "enchantment");

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final BooleanSupplier descriptionsByDefault;
    private final BooleanSupplier persistCooldowns;

    private final Map<UUID, Boolean> descriptions = new ConcurrentHashMap<>();
    private final Map<UUID, Map<EnchantmentId, Instant>> cooldowns = new ConcurrentHashMap<>();

    private final Set<UUID> here = ConcurrentHashMap.newKeySet();

    private final DataSynchronizer sync;

    static final String CHANNEL = "uxmenchants:descriptions";

    public SqlPlayerPreferences(
            Database database,
            String cooldownTable,
            String playerTable,
            Scheduler scheduler,
            Logger logger,
            BooleanSupplier descriptionsByDefault,
            BooleanSupplier persistCooldowns,
            DataSynchronizer sync) {
        this.cooldownTable = Objects.requireNonNull(cooldownTable, "cooldownTable");
        this.selectCooldownsSql = "SELECT enchantment, until_ms FROM " + cooldownTable + " WHERE player_id = ?";
        this.deleteCooldownSql = "DELETE FROM " + cooldownTable + " WHERE player_id = ? AND enchantment = ?";
        this.playerTable = Objects.requireNonNull(playerTable, "playerTable");
        this.selectPlayerSql = "SELECT descriptions FROM " + playerTable + " WHERE player_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.descriptionsByDefault = Objects.requireNonNull(descriptionsByDefault, "descriptionsByDefault");
        this.persistCooldowns = Objects.requireNonNull(persistCooldowns, "persistCooldowns");
        this.sync = Objects.requireNonNull(sync, "sync");
        sync.subscribe(CHANNEL, this::heard);
    }

    @Override
    public boolean descriptionsOn(UUID player) {
        Objects.requireNonNull(player, "player");
        Boolean chosen = descriptions.get(player);
        return chosen == null ? descriptionsByDefault.getAsBoolean() : chosen;
    }

    @Override
    public void setDescriptions(UUID player, boolean on) {
        Objects.requireNonNull(player, "player");
        descriptions.put(player, on);
        String upsert = database.dialect().upsert(playerTable, "player_id", PLAYER_COLUMNS);
        scheduler.async(() -> {
            write(upsert, statement -> {
                statement.setString(1, player.toString());
                statement.setInt(2, on ? 1 : 0);
            });
            tell(player);
        });
    }

    @Override
    public Optional<Instant> cooldownUntil(UUID player, EnchantmentId enchantment) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(enchantment, "enchantment");
        Map<EnchantmentId, Instant> held = cooldowns.get(player);
        return held == null ? Optional.empty() : Optional.ofNullable(held.get(enchantment));
    }

    @Override
    public void setCooldown(UUID player, EnchantmentId enchantment, Instant until) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(enchantment, "enchantment");
        Objects.requireNonNull(until, "until");
        cooldowns.computeIfAbsent(player, key -> new ConcurrentHashMap<>()).put(enchantment, until);
        if (!persistCooldowns.getAsBoolean()) {
            return;
        }
        String upsert = database.dialect().upsert(cooldownTable, COOLDOWN_KEY, COOLDOWN_COLUMNS);
        scheduler.async(() -> write(upsert, statement -> {
            statement.setString(1, player.toString());
            statement.setString(2, enchantment.value());
            statement.setLong(3, until.toEpochMilli());
        }));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        here.add(player);
        try {
            load(player);
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the preferences of {}; they start on the defaults", player, readFailed);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        UUID player = event.getPlayer().getUniqueId();
        here.remove(player);
        descriptions.remove(player);
        cooldowns.remove(player);
    }

    private void load(UUID player) {
        readDescriptions(player).ifPresent(chosen -> descriptions.put(player, chosen));
        if (!persistCooldowns.getAsBoolean()) {
            return;
        }
        Map<EnchantmentId, Instant> held = new ConcurrentHashMap<>();
        for (Cooldown row : database.transaction(sql -> sql.query(
                selectCooldownsSql,
                statement -> statement.setString(1, player.toString()),
                result -> new Cooldown(result.getString("enchantment"), result.getLong("until_ms"))))) {
            row.into(held);
        }
        if (!held.isEmpty()) {
            cooldowns.put(player, held);
        }
        forget(player, held);
    }

    private Optional<Boolean> readDescriptions(UUID player) {
        return database.transaction(sql -> sql.queryFirst(
                selectPlayerSql,
                statement -> statement.setString(1, player.toString()),
                row -> row.getInt("descriptions") != 0));
    }

    private void tell(UUID player) {
        try {
            sync.publish(CHANNEL, player.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that the description toggle of {} changed", player, notTold);
        }
    }

    private void heard(String message) {
        UUID player = UUID.fromString(message);
        if (!here.contains(player)) {
            return;
        }
        Optional<Boolean> fresh = readDescriptions(player);
        descriptions.compute(player, (ignored, held) -> here.contains(player) ? fresh.orElse(null) : null);
    }

    private void forget(UUID player, Map<EnchantmentId, Instant> held) {
        Instant now = Instant.now();
        for (Map.Entry<EnchantmentId, Instant> entry : Map.copyOf(held).entrySet()) {
            if (entry.getValue().isAfter(now)) {
                continue;
            }
            held.remove(entry.getKey());
            write(deleteCooldownSql, statement -> {
                statement.setString(1, player.toString());
                statement.setString(2, entry.getKey().value());
            });
        }
    }

    private void write(String sql, com.uxplima.uxmlib.storage.sql.StatementBinder binder) {
        try {
            database.inTransaction(handle -> handle.update(sql, binder));
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot write a preference row", writeFailed);
        }
    }

    private record Cooldown(String enchantment, long untilMs) {

        void into(Map<EnchantmentId, Instant> held) {
            try {
                held.put(EnchantmentId.of(enchantment), Instant.ofEpochMilli(untilMs));
            } catch (IllegalArgumentException renamedSinceItWasWritten) {
                // ignored
            }
        }
    }
}
