package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladePalette;
import com.rhineiris.swordlight.config.SwordlightConfig;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 原版剑刀光：突刺锥、横斩弧、竖劈弧。
 */
public final class SwordBladeFx {
    private static final double TILT_DEG = 22.5;
    private static final double TILT_RAD = Math.toRadians(TILT_DEG);

    private SwordBladeFx() {}

    private static Vec3 horizontalLook(Player player) {
        Vec3 l = player.getLookAngle();
        double xz = Math.sqrt(l.x * l.x + l.z * l.z);
        if (xz < 1e-4) {
            return new Vec3(0, 0, 1);
        }
        return new Vec3(l.x / xz, 0, l.z / xz);
    }

    private static Vec3 rotateAroundAxis(Vec3 v, Vec3 k, double theta) {
        double cos = Math.cos(theta);
        double sin = Math.sin(theta);
        Vec3 cross = k.cross(v);
        double dot = k.dot(v);
        return v.scale(cos).add(cross.scale(sin)).add(k.scale(dot * (1.0 - cos)));
    }

    private static Vec3 orthonormalPerp(Vec3 axis) {
        Vec3 aux = Math.abs(axis.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
        Vec3 p1 = axis.cross(aux);
        if (p1.lengthSqr() < 1e-10) {
            p1 = axis.cross(new Vec3(0, 0, 1));
        }
        return p1.normalize();
    }

    private static int scaledCount(int base, RandomSource rand, int extra) {
        double density = SwordlightConfig.PARTICLE_DENSITY.get();
        return Math.max(1, (int) Math.round((base + rand.nextInt(extra + 1)) * density));
    }

    private static DustParticleOptions primaryParticle(BladePalette palette, float grow, int index,
                                                       DustParticleOptions core) {
        return palette.cyclesAccent() ? palette.accent(grow, index) : core;
    }

    private static boolean skipArcSmoke(BladePalette palette) {
        return palette instanceof SwordMaterialPalette smp
                && (smp == SwordMaterialPalette.WOOD || smp == SwordMaterialPalette.NETHERITE);
    }

    /** 突刺：缩小锥体，减轻挡视野。 */
    public static void spawnThrustCone(Level level, Player player, LivingEntity target,
                                       BladePalette palette, ItemStack weapon) {
        RandomSource rand = player.getRandom();
        boolean enchanted = SwordBladeEnchantBoost.isEnchanted(weapon);
        var bb = target.getBoundingBox();
        Vec3 apex = new Vec3(bb.getCenter().x, bb.minY + target.getBbHeight() * 0.62, bb.getCenter().z);

        Vec3 chest = player.position().add(0.0D, player.getBbHeight() * 0.52D, 0.0D);
        Vec3 toPlayer = chest.subtract(apex);
        double xz = Math.sqrt(toPlayer.x * toPlayer.x + toPlayer.z * toPlayer.z);
        Vec3 axis = xz < 1e-4 ? new Vec3(0.0D, 0.0D, -1.0D) : new Vec3(toPlayer.x / xz, 0.0D, toPlayer.z / xz);

        Vec3 perp1 = orthonormalPerp(axis);
        Vec3 perp2 = axis.cross(perp1).normalize();

        double slantLen = 2.15 + rand.nextDouble() * 0.65;
        double baseRadius = 0.72 + rand.nextDouble() * 0.28;
        double halfAngle = Math.atan2(baseRadius, slantLen);

        float grow = (0.82f + rand.nextFloat() * 0.14f) * palette.vibrancyScale();
        DustParticleOptions core = palette.core(1.15f * grow);
        DustParticleOptions edge = palette.edge(0.82f * grow);
        DustParticleOptions blur = palette.blurTrail(0.52f * grow);

        int particleBudget = scaledCount(16, rand, 10);
        for (int i = 0; i < particleBudget; i++) {
            if (rand.nextFloat() < 0.14f) {
                continue;
            }
            double s = 0.06 + rand.nextDouble() * (slantLen - 0.10);
            double maxR = Math.tan(halfAngle) * s;
            double phi = rand.nextDouble() * Math.PI * 2;
            double rr = maxR * Math.sqrt(rand.nextDouble());
            Vec3 offset = perp1.scale(Math.cos(phi) * rr).add(perp2.scale(Math.sin(phi) * rr));
            Vec3 jitter = new Vec3(
                    (rand.nextDouble() - 0.5) * 0.04,
                    (rand.nextDouble() - 0.5) * 0.04,
                    (rand.nextDouble() - 0.5) * 0.04);
            Vec3 p = apex.add(axis.scale(s)).add(offset).add(jitter);
            double spread = 0.010 + rand.nextDouble() * 0.018;
            DustParticleOptions primary = primaryParticle(palette, 1.15f * grow, i, core);
            BladeParticleEmitter.emit(level, primary, p.x, p.y, p.z, 1, spread, spread * 0.85, spread, 0.18 + rand.nextDouble() * 0.06);
            if (rand.nextFloat() < 0.28f) {
                BladeParticleEmitter.emit(level, edge, p.x, p.y, p.z, 1, spread * 0.5, spread * 0.5, spread * 0.5, 0.22);
            }
            if (rand.nextFloat() < 0.14f) {
                BladeParticleEmitter.emit(level, blur, p.x, p.y, p.z, 1, spread, spread * 0.85, spread, 0.02);
            }
            if (enchanted && (i % SwordBladeEnchantBoost.sparkInterval(palette)) == 0) {
                SwordBladeEnchantBoost.sparkAt(level, p, palette, 0.8f);
            }
        }
        Vec3 tip = apex.add(axis.scale(slantLen * 0.75));
        if (enchanted) {
            SwordBladeEnchantBoost.sparkBurst(level, tip, palette);
        } else if (rand.nextFloat() < 0.35f) {
            BladeParticleEmitter.emit(level, ParticleTypes.CRIT, tip.x, tip.y, tip.z, 1, 0.08, 0.05, 0.08, 0.0);
        }
    }

    public static void spawnSweepTilted(Level level, Player player, BladePalette palette, ItemStack weapon) {
        RandomSource rand = player.getRandom();
        double tilt = (rand.nextDouble() * 2.0 - 1.0) * TILT_RAD;

        Vec3 fwd = player.getLookAngle().normalize();
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = fwd.cross(up);
        if (right.lengthSqr() < 1e-10) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        }
        right = right.normalize();

        Vec3 center = player.position()
                .add(0.0D, player.getBbHeight() * 0.72D, 0.0D)
                .add(fwd.scale(0.85D))
                .add(right.scale(0.12D + (rand.nextDouble() - 0.5) * 0.06));

        float phase = 0.92f + rand.nextFloat() * 0.12f;
        float grow = (0.85f + 0.35f * phase) * palette.vibrancyScale();
        spawnArc(level, player, palette, weapon, center, right, fwd, horizontalLook(player), tilt, phase, grow, rand, false, null);
    }

    public static void spawnSmashTilted(Level level, Player player, LivingEntity target,
                                        BladePalette palette, ItemStack weapon) {
        RandomSource rand = player.getRandom();
        double tilt = (rand.nextDouble() * 2.0 - 1.0) * TILT_RAD;

        Vec3 fwd = player.getLookAngle().normalize();
        Vec3 major = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 minor = fwd;

        Vec3 center = player.position()
                .add(0.0D, player.getBbHeight() * 0.72D, 0.0D)
                .add(fwd.scale(0.85D + (rand.nextDouble() - 0.5) * 0.08))
                .add(orthonormalPerp(fwd).scale((rand.nextDouble() - 0.5) * 0.1));

        float phase = 0.95f + rand.nextFloat() * 0.1f;
        float grow = (0.85f + 0.35f * phase) * palette.vibrancyScale();
        spawnArc(level, player, palette, weapon, center, major, minor, horizontalLook(player), tilt, phase, grow, rand, true, target);
    }

    private static void spawnArc(Level level, Player player, BladePalette palette, ItemStack weapon,
                                 Vec3 center, Vec3 major, Vec3 minor, Vec3 axisPitch, double tilt,
                                 float phase, float grow, RandomSource rand, boolean smash, LivingEntity target) {
        boolean enchanted = SwordBladeEnchantBoost.isEnchanted(weapon);
        DustParticleOptions core = palette.core(1.35f * grow);
        DustParticleOptions edge = palette.edge(0.95f * grow);
        DustParticleOptions ember = palette.ember(0.58f * grow);
        double len = Math.max(player.getBbWidth(), 0.7D) * (3.85D + 0.55D * phase) * (0.94 + rand.nextDouble() * 0.1);
        double thick = (1.10D + 0.20D * phase) * (0.92 + rand.nextDouble() * 0.12);
        int segments = scaledCount(20, rand, 6);
        DustParticleOptions blurTrail = palette.blurTrail(0.62f * grow);
        DustParticleOptions blurHot = palette.blurHot(0.48f * grow);

        for (int i = 0; i <= segments; ++i) {
            double t = i / (double) segments;
            double x = (t - 0.5D) * 2.0D;
            double w = Math.sin(Math.PI * t);
            Vec3 p = center
                    .add(major.scale(x * len))
                    .add(minor.scale((w - 0.5D) * thick * 1.85));
            Vec3 pr = center.add(rotateAroundAxis(p.subtract(center), axisPitch, tilt));

            double spread = 0.008 + 0.038 * w + rand.nextDouble() * 0.006;
            DustParticleOptions primary = primaryParticle(palette, 1.35f * grow, i, core);
            BladeParticleEmitter.emit(level, primary, pr.x, pr.y, pr.z, 1, spread * 0.65, spread * 0.65, spread * 0.65, 0.26);

            if ((i % 4) == 0) {
                BladeParticleEmitter.emit(level, edge, pr.x, pr.y, pr.z, 1, 0.006, 0.006, 0.006, 0.28);
            }
            if (w > 0.72 && (i % 9) == 0) {
                BladeParticleEmitter.emit(level, ember, pr.x, pr.y, pr.z, 1, 0.012, 0.010, 0.012, 0.32);
            }
            if (enchanted && w > 0.5 && (i % SwordBladeEnchantBoost.sparkInterval(palette)) == 0) {
                SwordBladeEnchantBoost.sparkAt(level, pr, palette, (float) w);
            }
            if ((i % 2) == 0) {
                double lagT = Mth.clamp(t - 0.07 - rand.nextDouble() * 0.06, 0.0, 1.0);
                double xLag = (lagT - 0.5D) * 2.0D;
                double wLag = Math.sin(Math.PI * lagT);
                Vec3 pLag = center
                        .add(major.scale(xLag * len))
                        .add(minor.scale((wLag - 0.5D) * thick * 1.85));
                Vec3 pSmear = pLag.add(minor.scale((rand.nextDouble() - 0.5) * 0.14))
                        .add(major.scale((rand.nextDouble() - 0.5) * len * 0.05));
                Vec3 prSmear = center.add(rotateAroundAxis(pSmear.subtract(center), axisPitch, tilt));
                double bsp = 0.022 + 0.055 * wLag;
                BladeParticleEmitter.emit(level, blurTrail, prSmear.x, prSmear.y, prSmear.z, 1, bsp, bsp * 0.88, bsp, 0.035);
                if (wLag > 0.2 && (i % 5) == 0) {
                    BladeParticleEmitter.emit(level, blurHot, prSmear.x, prSmear.y, prSmear.z, 1, bsp * 0.55, bsp * 0.5, bsp * 0.55, 0.03);
                }
                if (wLag > 0.35 && (i % 7) == 0 && !skipArcSmoke(palette)) {
                    BladeParticleEmitter.emit(level, ParticleTypes.LARGE_SMOKE, prSmear.x, prSmear.y + 0.03, prSmear.z, 1, 0.07, 0.04, 0.07, 0.002);
                }
            }
        }
        if (smash && target != null && rand.nextFloat() < 0.45f) {
            Vec3 c = target.getBoundingBox().getCenter();
            BladeParticleEmitter.emit(level, ParticleTypes.CRIT, c.x, c.y + 0.15, c.z, 2, 0.1, 0.08, 0.1, 0.0);
        }
    }
}
