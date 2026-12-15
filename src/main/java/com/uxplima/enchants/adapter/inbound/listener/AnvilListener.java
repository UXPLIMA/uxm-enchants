package com.uxplima.enchants.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.EnchantmentBooks;
import com.uxplima.enchants.adapter.outbound.item.ItemCharges;
import com.uxplima.enchants.application.ApplyEnchantment;
import com.uxplima.enchants.application.CombineItems;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.uxmlib.content.ContentNames;
import org.jspecify.annotations.Nullable;

public final class AnvilListener implements Listener {

    private static final int TOO_EXPENSIVE = 39;

    private final EnchantedItems items;
    private final ItemCharges charges;
    private final EnchantmentBooks books;

    private final com.uxplima.uxmlib.content.ForeignEnchantments foreign;
    private final ApplyEnchantment apply;
    private final CombineItems combine;
    private final Supplier<PluginSettings.Snapshot> settings;

    public AnvilListener(
            EnchantedItems items,
            ItemCharges charges,
            EnchantmentBooks books,
            com.uxplima.uxmlib.content.ForeignEnchantments foreign,
            ApplyEnchantment apply,
            CombineItems combine,
            Supplier<PluginSettings.Snapshot> settings) {
        this.items = Objects.requireNonNull(items, "items");
        this.charges = Objects.requireNonNull(charges, "charges");
        this.books = Objects.requireNonNull(books, "books");
        this.foreign = Objects.requireNonNull(foreign, "foreign");
        this.apply = Objects.requireNonNull(apply, "apply");
        this.combine = Objects.requireNonNull(combine, "combine");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepare(PrepareAnvilEvent event) {
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.anvil().enabled() || !snapshot.acquisition().anvil()) {
            return;
        }
        HumanEntity viewer = firstViewerOf(event);
        if (viewer == null) {
            return;
        }
        ItemStack target = event.getInventory().getFirstItem();
        ItemStack sacrifice = event.getInventory().getSecondItem();
        if (target == null || target.isEmpty() || sacrifice == null || sacrifice.isEmpty()) {
            return;
        }
        if (!snapshot.worlds().allows(viewer.getWorld().getName())) {
            return;
        }
        if (charges.isFuel(sacrifice)) {
            recharge(event, target);
            return;
        }
        result(event, viewer, target, sacrifice, snapshot);
    }

    private void recharge(PrepareAnvilEvent event, ItemStack target) {
        if (!items.carriesAny(target)) {
            return;
        }
        ItemStack drawn = baseOf(event, target);
        charges.recharge(drawn);
        event.setResult(drawn);
    }

    private void result(
            PrepareAnvilEvent event,
            HumanEntity viewer,
            ItemStack target,
            ItemStack sacrifice,
            PluginSettings.Snapshot snapshot) {
        EnchantmentSet held = items.read(target);
        Optional<EnchantmentBooks.Stored> book = books.read(sacrifice);
        EnchantmentSet outcome = book.isPresent()
                ? fromBook(viewer, target, held, book.get())
                : combine.run(viewer.getUniqueId(), ContentNames.upperOf(target), held, items.read(sacrifice))
                        .result();
        if (outcome.equals(held)) {
            return;
        }
        ItemStack drawn = baseOf(event, target);
        items.write(drawn, outcome);
        event.setResult(drawn);
        charge(event, snapshot, outcome.size() - held.size());
    }

    private static ItemStack baseOf(PrepareAnvilEvent event, ItemStack target) {
        ItemStack vanilla = event.getResult();
        return vanilla == null || vanilla.isEmpty() ? target.clone() : vanilla.clone();
    }

    private EnchantmentSet fromBook(
            HumanEntity viewer, ItemStack target, EnchantmentSet held, EnchantmentBooks.Stored stored) {
        ApplyEnchantment.Result outcome = apply.run(
                viewer.getUniqueId(),
                ContentNames.upperOf(target),
                held,
                stored.id(),
                stored.level(),
                AcquisitionRoute.ANVIL,
                foreign.on(target).keySet());
        if (outcome instanceof ApplyEnchantment.Result.Applied applied) {
            return applied.event().result();
        }
        return held;
    }

    private static void charge(PrepareAnvilEvent event, PluginSettings.Snapshot snapshot, int added) {
        if (snapshot.anvil().vanillaCosts() || added <= 0) {
            return;
        }
        AnvilView view = event.getView();
        double cost = 0.0;
        for (int at = 0; at < added; at++) {
            cost += snapshot.anvil().baseCost() * Math.pow(snapshot.anvil().costExponent(), at);
        }
        int total = view.getRepairCost() + (int) Math.ceil(cost);
        view.setRepairCost(Math.min(TOO_EXPENSIVE, total));
    }

    private static @Nullable HumanEntity firstViewerOf(PrepareAnvilEvent event) {
        return event.getView().getPlayer();
    }
}
