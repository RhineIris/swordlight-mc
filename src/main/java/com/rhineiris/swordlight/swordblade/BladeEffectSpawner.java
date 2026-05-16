package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladeAttackType;
import com.rhineiris.swordlight.api.BladeEffectContext;
import com.rhineiris.swordlight.api.BladePalette;
import com.rhineiris.swordlight.api.event.BladeEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;

/** 触发 Forge 事件并调用默认粒子逻辑。 */
public final class BladeEffectSpawner {
    private BladeEffectSpawner() {}

    public static void spawn(Level level, Player player, LivingEntity target,
                             ItemStack weapon, BladePalette palette, BladeAttackType attackType) {
        BladeEffectContext context = new BladeEffectContext(level, player, target, weapon, palette, attackType);
        if (MinecraftForge.EVENT_BUS.post(new BladeEffectEvent.Pre(context))) {
            return;
        }
        switch (attackType) {
            case THRUST -> SwordBladeFx.spawnThrustCone(level, player, target, palette, weapon);
            case SMASH -> SwordBladeFx.spawnSmashTilted(level, player, target, palette, weapon);
            case SWEEP -> SwordBladeFx.spawnSweepTilted(level, player, palette, weapon);
        }
        MinecraftForge.EVENT_BUS.post(new BladeEffectEvent.Post(context));
    }
}
