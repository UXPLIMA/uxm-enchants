package com.uxplima.enchants.application.port;

import java.util.UUID;

import com.uxplima.enchants.domain.CustomEnchantment;

public interface EnchantPermissions {

    boolean mayUse(UUID player, CustomEnchantment enchantment);

    boolean mayRollAtTable(UUID player, CustomEnchantment enchantment);
}
