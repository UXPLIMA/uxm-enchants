package com.uxplima.enchants.adapter.inbound.listener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import com.uxplima.enchants.adapter.outbound.PluginSettings;
import com.uxplima.enchants.adapter.outbound.effect.EffectContext;
import com.uxplima.enchants.adapter.outbound.effect.EffectDispatcher;
import com.uxplima.enchants.adapter.outbound.effect.EffectGate;
import com.uxplima.enchants.adapter.outbound.item.EnchantedItems;
import com.uxplima.enchants.adapter.outbound.item.ItemCharges;
import com.uxplima.enchants.application.FireEnchantments;
import com.uxplima.enchants.domain.EnchantmentSet;
import com.uxplima.enchants.domain.SlotGroup;
import com.uxplima.enchants.domain.effect.Trigger;
import org.jspecify.annotations.Nullable;

public final class Firing {

    private static final Map<EquipmentSlot, SlotGroup> SLOTS = slots();

    private final EnchantedItems items;
    private final ItemCharges charges;
    private final FireEnchantments fire;
    private final EffectDispatcher dispatcher;
    private final EffectGate gate;
    private final Supplier<PluginSettings.Snapshot> settings;
    private final RandomGenerator random;

    public Firing(
            EnchantedItems items,
            ItemCharges charges,
            FireEnchantments fire,
            EffectDispatcher dispatcher,
            EffectGate gate,
            Supplier<PluginSettings.Snapshot> settings,
            RandomGenerator random) {
        this.items = Objects.requireNonNull(items, "items");
        this.charges = Objects.requireNonNull(charges, "charges");
        this.fire = Objects.requireNonNull(fire, "fire");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.gate = Objects.requireNonNull(gate, "gate");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.random = Objects.requireNonNull(random, "random");
    }

    private static Map<EquipmentSlot, SlotGroup> slots() {
        Map<EquipmentSlot, SlotGroup> map = new LinkedHashMap<>();
        map.put(EquipmentSlot.HAND, SlotGroup.MAINHAND);
        map.put(EquipmentSlot.OFF_HAND, SlotGroup.OFFHAND);
        map.put(EquipmentSlot.HEAD, SlotGroup.HELMET);
        map.put(EquipmentSlot.CHEST, SlotGroup.CHESTPLATE);
        map.put(EquipmentSlot.LEGS, SlotGroup.LEGGINGS);
        map.put(EquipmentSlot.FEET, SlotGroup.BOOTS);
        return Map.copyOf(map);
    }

    public void run(Player player, Trigger trigger, @Nullable LivingEntity victim, @Nullable Block block) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(trigger, "trigger");
        PluginSettings.Snapshot snapshot = settings.get();
        if (!snapshot.worlds().allows(player.getWorld().getName())) {
            return;
        }
        PlayerInventory inventory = player.getInventory();
        for (Map.Entry<EquipmentSlot, SlotGroup> slot : SLOTS.entrySet()) {
            ItemStack held = inventory.getItem(slot.getKey());
            fireOne(player, trigger, victim, block, held, slot.getValue());
        }
    }

    private void fireOne(
            Player player,
            Trigger trigger,
            @Nullable LivingEntity victim,
            @Nullable Block block,
            ItemStack item,
            SlotGroup slot) {
        if (item.isEmpty()) {
            return;
        }
        EnchantmentSet set = items.read(item);
        if (set.isEmpty()) {
            return;
        }
        List<FireEnchantments.Planned> planned = fire.plan(
                player.getUniqueId(),
                slot,
                trigger,
                set,
                world -> settings.get().worlds().allows(world),
                player.getWorld().getName(),
                random,
                Instant.now());
        if (planned.isEmpty()) {
            return;
        }
        List<FireEnchantments.Planned> permitted = new ArrayList<>(planned.size());
        for (FireEnchantments.Planned one : planned) {
            if (gate.allows(player, one.effect())) {
                permitted.add(one);
            }
        }
        if (permitted.isEmpty()) {
            return;
        }
        if (!charges.canFire(item)) {
            return;
        }
        charges.consume(item);
        BlockState broken = block == null ? null : block.getState();
        dispatcher.run(
                permitted,
                one -> new EffectContext(
                        player, victim, block, broken, item, one.enchantment(), one.level(), one.effect()));
        for (FireEnchantments.Planned one : permitted) {
            gate.reward(player, one.effect());
        }
    }
}
