package com.uxplima.enchants.adapter.outbound.effect;

import java.util.Iterator;
import java.util.Objects;

import org.bukkit.Bukkit;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

final class Smelting {

    private Smelting() {}

    static ItemStack of(ItemStack drop) {
        Objects.requireNonNull(drop, "drop");
        Iterator<Recipe> recipes = Bukkit.recipeIterator();
        while (recipes.hasNext()) {
            Recipe recipe = recipes.next();
            if (!(recipe instanceof FurnaceRecipe furnace)) {
                continue;
            }
            if (furnace.getInputChoice().test(drop)) {
                ItemStack cooked = furnace.getResult().clone();
                cooked.setAmount(cooked.getAmount() * drop.getAmount());
                return cooked;
            }
        }
        return drop;
    }
}
