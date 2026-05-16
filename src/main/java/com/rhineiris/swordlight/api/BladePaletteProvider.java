package com.rhineiris.swordlight.api;

import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * 根据主手物品解析刀光配色；后注册者优先于先注册者。
 */
@FunctionalInterface
public interface BladePaletteProvider {
    Optional<BladePalette> resolve(ItemStack stack);
}
