package com.rhineiris.swordlight.swordblade;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * 服务端 {@link ServerLevel#sendParticles} 与客户端 {@link Level#addParticle} 统一入口。
 */
public final class BladeParticleEmitter {
    private BladeParticleEmitter() {}

    public static void emit(Level level, ParticleOptions particle, double x, double y, double z,
                           int count, double spreadX, double spreadY, double spreadZ, double speed) {
        if (count <= 0) {
            return;
        }
        if (level instanceof ServerLevel server) {
            server.sendParticles(particle, x, y, z, count, spreadX, spreadY, spreadZ, speed);
            return;
        }
        if (!level.isClientSide()) {
            return;
        }
        var rand = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (rand.nextDouble() - 0.5) * 2.0 * spreadX;
            double oy = (rand.nextDouble() - 0.5) * 2.0 * spreadY;
            double oz = (rand.nextDouble() - 0.5) * 2.0 * spreadZ;
            double vx = speed == 0.0 ? 0.0 : (rand.nextDouble() - 0.5) * speed;
            double vy = speed == 0.0 ? 0.0 : (rand.nextDouble() - 0.5) * speed;
            double vz = speed == 0.0 ? 0.0 : (rand.nextDouble() - 0.5) * speed;
            level.addParticle(particle, x + ox, y + oy, z + oz, vx, vy, vz);
        }
    }
}
