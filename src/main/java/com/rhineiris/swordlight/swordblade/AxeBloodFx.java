package com.rhineiris.swordlight.swordblade;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 斧头命中：胸部位置红石块碎片 + 红石粉粉尘，模拟血液飞溅。
 */
public final class AxeBloodFx {
    private static final DustParticleOptions REDSTONE_DUST =
            new DustParticleOptions(new Vector3f(0.90f, 0.04f, 0.04f), 1.05f);
    private static final DustParticleOptions BLOOD_DUST =
            new DustParticleOptions(new Vector3f(0.72f, 0.05f, 0.06f), 0.88f);

    private AxeBloodFx() {}

    public static void spawnChestSplatter(Level level, LivingEntity target) {
        RandomSource rand = target.getRandom();
        Vec3 chest = new Vec3(
                target.getX(),
                target.getY() + target.getBbHeight() * 0.58,
                target.getZ());

        var redstoneChip = new BlockParticleOption(
                ParticleTypes.BLOCK,
                Blocks.REDSTONE_BLOCK.defaultBlockState());

        double spreadW = Math.max(target.getBbWidth() * 0.22, 0.12);
        double spreadH = Math.max(target.getBbHeight() * 0.18, 0.10);

        BladeParticleEmitter.emit(level, redstoneChip, chest.x, chest.y, chest.z, 22,
                spreadW, spreadH, spreadW, 0.14);

        BladeParticleEmitter.emit(level, REDSTONE_DUST, chest.x, chest.y, chest.z, 26,
                spreadW * 1.1, spreadH * 1.2, spreadW * 1.1, 0.04);

        BladeParticleEmitter.emit(level, BLOOD_DUST, chest.x, chest.y, chest.z, 14,
                spreadW * 0.85, spreadH, spreadW * 0.85, 0.02);

        for (int i = 0; i < 8; ++i) {
            double ox = (rand.nextDouble() - 0.5) * spreadW * 2.2;
            double oy = (rand.nextDouble() - 0.5) * spreadH * 1.6;
            double oz = (rand.nextDouble() - 0.5) * spreadW * 2.2;
            BladeParticleEmitter.emit(level, REDSTONE_DUST,
                    chest.x + ox, chest.y + oy, chest.z + oz,
                    1, 0.05, 0.04, 0.05, 0.01);
        }
    }
}
