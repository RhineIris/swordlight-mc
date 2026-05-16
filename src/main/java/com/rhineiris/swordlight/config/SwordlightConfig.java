package com.rhineiris.swordlight.config;

import com.rhineiris.swordlight.swordblade.SwordMaterialPalette;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 通用配置：{@code config/swordlight-common.toml}
 */
public final class SwordlightConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue RUN_ON_SERVER;
    public static final ForgeConfigSpec.BooleanValue RUN_ON_CLIENT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BLADE_LIGHT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AXE_BLOOD;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_FULL_CHARGE;
    public static final ForgeConfigSpec.BooleanValue USE_ITEM_TAGS;
    public static final ForgeConfigSpec.DoubleValue PARTICLE_DENSITY;
    public static final ForgeConfigSpec.ConfigValue<String> TAG_FALLBACK_PALETTE;

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("general");
        RUN_ON_SERVER = BUILDER
                .comment("Run blade effects on server (dedicated server / singleplayer integrated server).",
                        "All nearby players see particles. Default ON.",
                        "Turn OFF only if you use client-only mode exclusively on this installation.")
                .define("runOnServer", true);
        RUN_ON_CLIENT = BUILDER
                .comment("Run blade effects on client (local-only particles).",
                        "Use when this JAR is installed ONLY on the game client connecting to a server WITHOUT this mod.",
                        "Keep OFF when both sides have the mod (default) to avoid duplicate particles in singleplayer.")
                .define("runOnClient", false);
        ENABLE_BLADE_LIGHT = BUILDER
                .comment("Enable sword blade-light particles.")
                .define("enableBladeLight", true);
        ENABLE_AXE_BLOOD = BUILDER
                .comment("Enable axe hit blood-like particles on targets.")
                .define("enableAxeBlood", true);
        REQUIRE_FULL_CHARGE = BUILDER
                .comment("Blade light only triggers on full-charge attacks (attack strength scale >= 1).")
                .define("requireFullCharge", true);
        USE_ITEM_TAGS = BUILDER
                .comment("If true, items in tag swordlight:blade_weapons also receive blade light (with tag fallback palette).")
                .define("useItemTags", true);
        PARTICLE_DENSITY = BUILDER
                .comment("Particle amount multiplier for blade light (0.25 ~ 2.0).")
                .defineInRange("particleDensity", 1.0, 0.25, 2.0);
        TAG_FALLBACK_PALETTE = BUILDER
                .comment("Palette for tag-only weapons: WOOD, STONE, IRON, GOLD, DIAMOND, NETHERITE.")
                .define("tagFallbackPalette", "IRON");
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private SwordlightConfig() {}

    public static SwordMaterialPalette tagFallbackPalette() {
        try {
            return SwordMaterialPalette.valueOf(TAG_FALLBACK_PALETTE.get().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return SwordMaterialPalette.IRON;
        }
    }
}
