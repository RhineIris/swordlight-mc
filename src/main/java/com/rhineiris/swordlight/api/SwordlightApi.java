package com.rhineiris.swordlight.api;

import com.rhineiris.swordlight.swordblade.BladePaletteRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * 刀光剑影公开 API：供其他 Mod 注册配色、查询解析结果。
 * <p>
 * 在 FML 公共设置阶段（或之后）调用注册方法；监听 {@link com.rhineiris.swordlight.api.event.BladeEffectEvent}
 * 可拦截或追加粒子。
 */
public final class SwordlightApi {
    private SwordlightApi() {}

    /** 注册物品 → 固定配色（后注册覆盖先注册）。 */
    public static void registerBladePalette(Item item, BladePalette palette) {
        Objects.requireNonNull(item);
        Objects.requireNonNull(palette);
        BladePaletteRegistry.registerItem(item, palette);
    }

    /** 注册物品 ID → 固定配色。 */
    public static void registerBladePalette(ResourceLocation itemId, BladePalette palette) {
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown item: " + itemId);
        }
        registerBladePalette(item, palette);
    }

    /** 注册条件配色提供者（可用于整类 Mod 武器）。 */
    public static void registerBladePaletteProvider(Predicate<ItemStack> predicate, BladePalette palette) {
        BladePaletteRegistry.registerProvider(stack -> predicate.test(stack) ? Optional.of(palette) : Optional.empty());
    }

    /** 注册自定义解析逻辑（优先级高于物品映射，低于后注册的 Provider）。 */
    public static void registerBladePaletteProvider(BladePaletteProvider provider) {
        BladePaletteRegistry.registerProvider(provider);
    }

    /** 解析主手物品对应的刀光配色（含原版、标签 fallback、API 注册）。 */
    public static Optional<BladePalette> resolvePalette(ItemStack stack) {
        return BladePaletteRegistry.resolve(stack);
    }

    /** 内置原版配色枚举名，可供配置或文档引用。 */
    public static Optional<BladePalette> vanillaPalette(String name) {
        return BladePaletteRegistry.vanillaByName(name);
    }
}
