package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladeAttackType;
import com.rhineiris.swordlight.api.BladePalette;
import com.rhineiris.swordlight.config.SwordlightConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 服务端与客户端共用的刀光 / 斧血液判定与生成。 */
public final class BladeEffectLogic {
    private BladeEffectLogic() {}

    public static void handleAttackHit(Player player, LivingEntity target, Level level) {
        ItemStack mainHand = player.getMainHandItem();

        if (SwordlightConfig.ENABLE_AXE_BLOOD.get() && BladePaletteRegistry.hasAxeBlood(mainHand)) {
            AxeBloodFx.spawnChestSplatter(level, target);
            return;
        }

        if (!SwordlightConfig.ENABLE_BLADE_LIGHT.get()) {
            return;
        }

        BladePalette palette = BladePaletteRegistry.resolve(mainHand).orElse(null);
        if (palette == null) {
            return;
        }
        if (!BladeAttackResolver.isFullCharge(player)) {
            return;
        }

        BladeAttackType attackType = BladeAttackResolver.resolve(player, player.isSprinting());
        BladeEffectSpawner.spawn(level, player, target, mainHand, palette, attackType);
    }
}
