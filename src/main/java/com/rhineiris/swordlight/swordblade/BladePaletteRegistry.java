package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladePalette;
import com.rhineiris.swordlight.api.BladePaletteProvider;
import com.rhineiris.swordlight.config.SwordlightConfig;
import com.rhineiris.swordlight.SwordlightMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 配色解析：API 注册 → 原版枚举 → 物品标签 fallback。
 */
public final class BladePaletteRegistry {
    public static final TagKey<Item> BLADE_WEAPONS = TagKey.create(
            Registries.ITEM, ResourceLocation.tryParse(SwordlightMod.MOD_ID + ":blade_weapons"));
    public static final TagKey<Item> AXE_BLOOD_WEAPONS = TagKey.create(
            Registries.ITEM, ResourceLocation.tryParse(SwordlightMod.MOD_ID + ":axe_blood_weapons"));

    private static final Map<Item, BladePalette> BY_ITEM = new HashMap<>();
    private static final List<BladePaletteProvider> PROVIDERS = new ArrayList<>();

    private BladePaletteRegistry() {}

    public static void registerItem(Item item, BladePalette palette) {
        BY_ITEM.put(item, palette);
    }

    public static void registerProvider(BladePaletteProvider provider) {
        PROVIDERS.add(provider);
    }

    public static Optional<BladePalette> resolve(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        Item item = stack.getItem();

        BladePalette mapped = BY_ITEM.get(item);
        if (mapped != null) {
            return Optional.of(mapped);
        }

        for (int i = PROVIDERS.size() - 1; i >= 0; i--) {
            Optional<BladePalette> fromProvider = PROVIDERS.get(i).resolve(stack);
            if (fromProvider.isPresent()) {
                return fromProvider;
            }
        }

        SwordMaterialPalette vanilla = SwordMaterialPalette.fromVanillaItem(item);
        if (vanilla != null) {
            return Optional.of(vanilla);
        }

        if (SwordlightConfig.USE_ITEM_TAGS.get() && stack.is(BLADE_WEAPONS)) {
            return Optional.of(SwordlightConfig.tagFallbackPalette());
        }

        return Optional.empty();
    }

    public static boolean hasAxeBlood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (!SwordlightConfig.USE_ITEM_TAGS.get()) {
            return stack.getItem() instanceof net.minecraft.world.item.AxeItem;
        }
        return stack.is(AXE_BLOOD_WEAPONS);
    }

    public static Optional<BladePalette> vanillaByName(String name) {
        try {
            return Optional.of(SwordMaterialPalette.valueOf(name.trim().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
