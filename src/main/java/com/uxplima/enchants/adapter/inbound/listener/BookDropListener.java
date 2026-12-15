package com.uxplima.enchants.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.EnchantmentBooks;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.message.Keys;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.uxmlib.content.ContentNames;
import com.uxplima.uxmlib.content.ForeignEnchantments;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class BookDropListener implements Listener {

    private final EnchantedItems items;
    private final EnchantmentBooks books;
    private final ForeignEnchantments foreign;
    private final ApplyEnchantment apply;
    private final Messages messages;
    private final Supplier<PluginSettings.Snapshot> settings;

    public BookDropListener(
            EnchantedItems items,
            EnchantmentBooks books,
            ForeignEnchantments foreign,
            ApplyEnchantment apply,
            Messages messages,
            Supplier<PluginSettings.Snapshot> settings) {
        this.items = Objects.requireNonNull(items, "items");
        this.books = Objects.requireNonNull(books, "books");
        this.foreign = Objects.requireNonNull(foreign, "foreign");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.dragAndDrop().enabled() || event.getClick() != ClickType.LEFT) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)
                || event.getClickedInventory() == null
                || !event.getClickedInventory().equals(player.getInventory())) {
            return;
        }
        if (!snapshot.worlds().allows(player.getWorld().getName())) {
            return;
        }
        ItemStack cursor = event.getCursor();
        ItemStack target = event.getCurrentItem();
        if (target == null || target.isEmpty() || target.getAmount() > 1) {
            return;
        }
        books.read(cursor).ifPresent(stored -> applyOne(event, player, cursor, target, stored, snapshot));
    }

    private void applyOne(
            InventoryClickEvent event,
            Player player,
            ItemStack cursor,
            ItemStack target,
            EnchantmentBooks.Stored stored,
            PluginSettings.Snapshot snapshot) {
        int price = snapshot.dragAndDrop().costAt(stored.level());
        if (player.getLevel() < price) {
            event.setCancelled(true);
            messages.send(player, Keys.DROP_TOO_EXPENSIVE, Text.placeholder("levels", String.valueOf(price)));
            return;
        }
        EnchantmentSet held = items.read(target);
        Optional<EnchantmentSet> applied = applied(player, target, held, stored);
        if (applied.isEmpty()) {
            event.setCancelled(true);
            messages.send(player, Keys.DROP_REFUSED);
            return;
        }
        event.setCancelled(true);
        items.write(target, applied.get());
        player.setLevel(player.getLevel() - price);
        cursor.setAmount(cursor.getAmount() - 1);
        player.getOpenInventory().setCursor(cursor.getAmount() <= 0 ? null : cursor);
        messages.send(player, Keys.DROP_APPLIED);
    }

    private Optional<EnchantmentSet> applied(
            Player player, ItemStack target, EnchantmentSet held, EnchantmentBooks.Stored stored) {
        ApplyEnchantment.Result outcome = apply.run(
                player.getUniqueId(),
                ContentNames.upperOf(target),
                held,
                stored.id(),
                stored.level(),
                AcquisitionRoute.ANVIL,
                foreign.on(target).keySet());
        if (outcome instanceof ApplyEnchantment.Result.Applied ok
                && !ok.event().result().equals(held)) {
            return Optional.of(ok.event().result());
        }
        return Optional.empty();
    }
}
