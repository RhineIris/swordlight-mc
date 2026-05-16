package com.rhineiris.swordlight.api;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 一次刀光生成时的上下文。
 */
public record BladeEffectContext(
        Level level,
        Player player,
        LivingEntity target,
        ItemStack weapon,
        BladePalette palette,
        BladeAttackType attackType
) {}
