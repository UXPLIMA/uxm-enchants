package com.uxplima.enchants.adapter.inbound.listener;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.item.EnchantmentBooks;
import com.uxplima.enchants.application.RollAcquisition;
import com.uxplima.enchants.domain.AcquisitionRoute;
import com.uxplima.enchants.domain.acquisition.Rolls;

public final class VillagerListener implements Listener {

    private final EnchantmentBooks books;
    private final RollAcquisition roll;
    private final Supplier<PluginSettings.Snapshot> settings;
    private final RandomGenerator random;

    public VillagerListener(
            EnchantmentBooks books,
            RollAcquisition roll,
            Supplier<PluginSettings.Snapshot> settings,
            RandomGenerator random) {
        this.books = Objects.requireNonNull(books, "books");
        this.roll = Objects.requireNonNull(roll, "roll");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.random = Objects.requireNonNull(random, "random");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onAcquire(VillagerAcquireTradeEvent event) {
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.acquisition().villager().enabled()) {
            return;
        }
        if (!snapshot.worlds().allows(event.getEntity().getWorld().getName())) {
            return;
        }
        MerchantRecipe recipe = event.getRecipe();
        if (recipe.getResult().getType() != books.material()) {
            return;
        }
        List<Rolls.Grant> granted = roll.run(
                nobody(),
                books.material().name(),
                1,
                AcquisitionRoute.VILLAGER,
                snapshot.acquisition().villager(),
                random);
        if (granted.isEmpty()) {
            return;
        }
        event.setRecipe(sameTradeWith(
                recipe,
                books.create(granted.get(0).enchantment().id(), granted.get(0).level())));
    }

    private static MerchantRecipe sameTradeWith(MerchantRecipe original, ItemStack result) {
        MerchantRecipe replacement = new MerchantRecipe(
                result,
                original.getUses(),
                original.getMaxUses(),
                original.hasExperienceReward(),
                original.getVillagerExperience(),
                original.getPriceMultiplier(),
                original.getDemand(),
                original.getSpecialPrice());
        replacement.setIngredients(original.getIngredients());
        return replacement;
    }

    private static UUID nobody() {
        return new UUID(0L, 0L);
    }
}
