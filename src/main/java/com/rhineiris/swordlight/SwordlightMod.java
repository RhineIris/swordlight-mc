package com.rhineiris.swordlight;

import com.mojang.logging.LogUtils;
import com.rhineiris.swordlight.config.SwordlightConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SwordlightMod.MOD_ID)
public final class SwordlightMod {
    public static final String MOD_ID = "swordlight";

    private static final Logger LOGGER = LogUtils.getLogger();

    public SwordlightMod() {
        var modContext = FMLJavaModLoadingContext.get();
        modContext.registerConfig(ModConfig.Type.COMMON, SwordlightConfig.SPEC);
        modContext.registerExtensionPoint(
                net.minecraftforge.fml.IExtensionPoint.DisplayTest.class,
                () -> new net.minecraftforge.fml.IExtensionPoint.DisplayTest(
                        () -> "IGNORE_ALL_VERSION",
                        (remoteVersion, isServer) -> true));
        LOGGER.info("Swordlight (刀光剑影) loaded");
    }
}
