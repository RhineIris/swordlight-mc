package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladePalette;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.joml.Vector3f;

/**
 * 原版六类剑刀光配色。
 */
public enum SwordMaterialPalette implements BladePalette {
    WOOD(
            rgb(0.55f, 0.35f, 0.18f),
            rgb(0.75f, 0.52f, 0.28f),
            rgb(0.88f, 0.68f, 0.42f),
            rgb(0.28f, 0.16f, 0.07f),
            rgb(0.48f, 0.30f, 0.14f)),
    STONE(
            rgb(0.52f, 0.52f, 0.55f),
            rgb(0.70f, 0.70f, 0.74f),
            rgb(0.84f, 0.84f, 0.88f),
            rgb(0.32f, 0.32f, 0.35f),
            rgb(0.46f, 0.46f, 0.50f)),
    IRON(
            rgb(0.82f, 0.86f, 0.92f),
            rgb(0.94f, 0.96f, 1.00f),
            rgb(1.00f, 1.00f, 1.00f),
            rgb(0.48f, 0.52f, 0.58f),
            rgb(0.68f, 0.72f, 0.80f)),
    GOLD(
            rgb(1.00f, 0.78f, 0.02f),
            rgb(1.00f, 0.92f, 0.18f),
            rgb(1.00f, 1.00f, 0.55f),
            rgb(0.62f, 0.40f, 0.00f),
            rgb(0.92f, 0.62f, 0.02f)),
    DIAMOND(
            rgb(0.00f, 0.82f, 1.00f),
            rgb(0.20f, 0.94f, 1.00f),
            rgb(0.50f, 1.00f, 1.00f),
            rgb(0.00f, 0.42f, 0.78f),
            rgb(0.08f, 0.68f, 1.00f)),
    NETHERITE(
            rgb(0.52f, 0.10f, 0.72f),
            rgb(0.72f, 0.22f, 0.92f),
            rgb(0.88f, 0.42f, 1.00f),
            rgb(0.26f, 0.04f, 0.38f),
            rgb(0.58f, 0.14f, 0.78f));

    private final Vector3f coreRgb;
    private final Vector3f edgeRgb;
    private final Vector3f emberRgb;
    private final Vector3f blurTrailRgb;
    private final Vector3f blurHotRgb;

    SwordMaterialPalette(Vector3f coreRgb, Vector3f edgeRgb, Vector3f emberRgb,
                         Vector3f blurTrailRgb, Vector3f blurHotRgb) {
        this.coreRgb = coreRgb;
        this.edgeRgb = edgeRgb;
        this.emberRgb = emberRgb;
        this.blurTrailRgb = blurTrailRgb;
        this.blurHotRgb = blurHotRgb;
    }

    private static Vector3f rgb(float r, float g, float b) {
        return new Vector3f(r, g, b);
    }

    @Override
    public DustParticleOptions core(float scale) {
        return new DustParticleOptions(new Vector3f(coreRgb), scale);
    }

    @Override
    public DustParticleOptions edge(float scale) {
        return new DustParticleOptions(new Vector3f(edgeRgb), scale);
    }

    @Override
    public DustParticleOptions ember(float scale) {
        return new DustParticleOptions(new Vector3f(emberRgb), scale);
    }

    @Override
    public DustParticleOptions blurTrail(float scale) {
        return new DustParticleOptions(new Vector3f(blurTrailRgb), scale);
    }

    @Override
    public DustParticleOptions blurHot(float scale) {
        return new DustParticleOptions(new Vector3f(blurHotRgb), scale);
    }

    @Override
    public boolean cyclesAccent() {
        return this == NETHERITE;
    }

    @Override
    public DustParticleOptions accent(float scale, int tick) {
        return cyclesAccent() ? netheriteAccent(scale, tick) : core(scale);
    }

    public DustParticleOptions netheriteAccent(float scale, int tick) {
        return switch (tick % 3) {
            case 0 -> core(scale);
            case 1 -> edge(scale);
            default -> ember(scale);
        };
    }

    @Override
    public float vibrancyScale() {
        return switch (this) {
            case DIAMOND, GOLD -> 1.14f;
            default -> 1.0f;
        };
    }

    public static SwordMaterialPalette fromVanillaItem(Item item) {
        if (item == Items.WOODEN_SWORD) {
            return WOOD;
        }
        if (item == Items.STONE_SWORD) {
            return STONE;
        }
        if (item == Items.IRON_SWORD) {
            return IRON;
        }
        if (item == Items.GOLDEN_SWORD) {
            return GOLD;
        }
        if (item == Items.DIAMOND_SWORD) {
            return DIAMOND;
        }
        if (item == Items.NETHERITE_SWORD) {
            return NETHERITE;
        }
        return null;
    }
}
