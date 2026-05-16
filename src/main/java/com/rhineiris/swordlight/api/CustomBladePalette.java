package com.rhineiris.swordlight.api;

import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;

/**
 * 用 RGB 定义的五色刀光配色，供其他 Mod 快速注册。
 */
public final class CustomBladePalette implements BladePalette {
    private final Vector3f core;
    private final Vector3f edge;
    private final Vector3f ember;
    private final Vector3f blurTrail;
    private final Vector3f blurHot;
    private final float vibrancy;
    private final boolean cyclesAccent;

    public CustomBladePalette(float coreR, float coreG, float coreB,
                              float edgeR, float edgeG, float edgeB,
                              float emberR, float emberG, float emberB,
                              float trailR, float trailG, float trailB,
                              float hotR, float hotG, float hotB) {
        this(coreR, coreG, coreB, edgeR, edgeG, edgeB, emberR, emberG, emberB,
                trailR, trailG, trailB, hotR, hotG, hotB, 1.0f, false);
    }

    public CustomBladePalette(float coreR, float coreG, float coreB,
                              float edgeR, float edgeG, float edgeB,
                              float emberR, float emberG, float emberB,
                              float trailR, float trailG, float trailB,
                              float hotR, float hotG, float hotB,
                              float vibrancy, boolean cyclesAccent) {
        this.core = new Vector3f(coreR, coreG, coreB);
        this.edge = new Vector3f(edgeR, edgeG, edgeB);
        this.ember = new Vector3f(emberR, emberG, emberB);
        this.blurTrail = new Vector3f(trailR, trailG, trailB);
        this.blurHot = new Vector3f(hotR, hotG, hotB);
        this.vibrancy = vibrancy;
        this.cyclesAccent = cyclesAccent;
    }

    @Override
    public DustParticleOptions core(float scale) {
        return dust(core, scale);
    }

    @Override
    public DustParticleOptions edge(float scale) {
        return dust(edge, scale);
    }

    @Override
    public DustParticleOptions ember(float scale) {
        return dust(ember, scale);
    }

    @Override
    public DustParticleOptions blurTrail(float scale) {
        return dust(blurTrail, scale);
    }

    @Override
    public DustParticleOptions blurHot(float scale) {
        return dust(blurHot, scale);
    }

    @Override
    public float vibrancyScale() {
        return vibrancy;
    }

    @Override
    public boolean cyclesAccent() {
        return cyclesAccent;
    }

    @Override
    public DustParticleOptions accent(float scale, int tick) {
        if (!cyclesAccent) {
            return core(scale);
        }
        return switch (tick % 3) {
            case 0 -> core(scale);
            case 1 -> edge(scale);
            default -> ember(scale);
        };
    }

    private static DustParticleOptions dust(Vector3f rgb, float scale) {
        return new DustParticleOptions(new Vector3f(rgb), scale);
    }
}
