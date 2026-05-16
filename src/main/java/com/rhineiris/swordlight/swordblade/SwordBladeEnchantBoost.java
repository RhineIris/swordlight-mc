package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladePalette;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 附魔刀光点缀：钻石纯 glow；金/end_rod；下界合金/enchant 紫意。
 */
public final class SwordBladeEnchantBoost {
    private SwordBladeEnchantBoost() {}

    public static boolean isEnchanted(ItemStack weapon) {
        return !weapon.isEmpty() && weapon.isEnchanted();
    }

    public static int sparkInterval(BladePalette palette) {
        if (palette instanceof SwordMaterialPalette smp) {
            return switch (smp) {
                case DIAMOND -> 6;
                case GOLD -> 8;
                default -> 10;
            };
        }
        return 10;
    }

    public static void sparkAt(Level level, Vec3 pos, BladePalette palette, float weight) {
        if (palette instanceof SwordMaterialPalette smp) {
            sparkVanilla(level, pos, smp, weight);
        } else if (weight >= 0.6f) {
            double spread = 0.035 + weight * 0.04;
            BladeParticleEmitter.emit(level, ParticleTypes.ENCHANT, pos.x, pos.y, pos.z,
                    1, spread, spread, spread, 0.2);
        }
    }

    public static void sparkBurst(Level level, Vec3 pos, BladePalette palette) {
        if (palette instanceof SwordMaterialPalette smp) {
            sparkBurstVanilla(level, pos, smp);
        } else {
            BladeParticleEmitter.emit(level, ParticleTypes.ENCHANT, pos.x, pos.y, pos.z,
                    2, 0.08, 0.08, 0.08, 0.25);
        }
    }

    private static void sparkVanilla(Level level, Vec3 pos, SwordMaterialPalette palette, float weight) {
        float threshold = palette == SwordMaterialPalette.DIAMOND ? 0.42f : 0.55f;
        if (weight < threshold) {
            return;
        }
        double spread = 0.035 + weight * 0.04;

        switch (palette) {
            case DIAMOND -> BladeParticleEmitter.emit(level, ParticleTypes.GLOW, pos.x, pos.y, pos.z,
                    2, spread, spread, spread, 0.01);
            case NETHERITE -> BladeParticleEmitter.emit(level, ParticleTypes.ENCHANT, pos.x, pos.y, pos.z,
                    1, spread, spread, spread, 0.22);
            case GOLD -> BladeParticleEmitter.emit(level, ParticleTypes.END_ROD, pos.x, pos.y, pos.z,
                    2, spread * 0.45, spread * 0.45, spread * 0.45, 0.04);
            case IRON -> BladeParticleEmitter.emit(level, ParticleTypes.END_ROD, pos.x, pos.y, pos.z,
                    1, spread * 0.45, spread * 0.45, spread * 0.45, 0.03);
            default -> {
                if (weight > 0.72f) {
                    BladeParticleEmitter.emit(level, ParticleTypes.ENCHANT, pos.x, pos.y, pos.z,
                            1, spread, spread, spread, 0.2);
                }
            }
        }
    }

    private static void sparkBurstVanilla(Level level, Vec3 pos, SwordMaterialPalette palette) {
        switch (palette) {
            case DIAMOND -> BladeParticleEmitter.emit(level, ParticleTypes.GLOW, pos.x, pos.y, pos.z,
                    7, 0.10, 0.10, 0.10, 0.01);
            case NETHERITE -> BladeParticleEmitter.emit(level, ParticleTypes.ENCHANT, pos.x, pos.y, pos.z,
                    4, 0.09, 0.09, 0.09, 0.28);
            case GOLD -> BladeParticleEmitter.emit(level, ParticleTypes.END_ROD, pos.x, pos.y, pos.z,
                    3, 0.07, 0.07, 0.07, 0.05);
            case IRON -> BladeParticleEmitter.emit(level, ParticleTypes.END_ROD, pos.x, pos.y, pos.z,
                    2, 0.06, 0.06, 0.06, 0.04);
            default -> BladeParticleEmitter.emit(level, ParticleTypes.ENCHANT, pos.x, pos.y, pos.z,
                    2, 0.08, 0.08, 0.08, 0.25);
        }
    }
}
