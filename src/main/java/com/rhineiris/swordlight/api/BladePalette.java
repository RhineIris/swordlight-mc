package com.rhineiris.swordlight.api;

import net.minecraft.core.particles.DustParticleOptions;

/**
 * 刀光粒子配色，可由其他 Mod 通过 {@link SwordlightApi} 注册自定义实现。
 */
public interface BladePalette {

    DustParticleOptions core(float scale);

    DustParticleOptions edge(float scale);

    DustParticleOptions ember(float scale);

    DustParticleOptions blurTrail(float scale);

    DustParticleOptions blurHot(float scale);

    /** 鲜艳度倍率（影响粉尘粒子尺寸，默认 1.0）。 */
    default float vibrancyScale() {
        return 1.0f;
    }

    /** 是否沿刀光弧交替使用 accent 颜色（如下界合金紫系）。 */
    default boolean cyclesAccent() {
        return false;
    }

    /** 弧上主粒子颜色；默认与 core 相同。 */
    default DustParticleOptions accent(float scale, int tick) {
        return core(scale);
    }
}
