package com.rhineiris.swordlight.client;

import com.rhineiris.swordlight.SwordlightMod;
import com.rhineiris.swordlight.config.SwordlightConfig;
import com.rhineiris.swordlight.swordblade.BladeAttackResolver;
import com.rhineiris.swordlight.swordblade.BladeEffectLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 仅客户端安装时：本地可见粒子（连接无 Mod 服务端时使用）。
 */
@Mod.EventBusSubscriber(modid = SwordlightMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SwordBladeClientHandler {
    private SwordBladeClientHandler() {}

    private static boolean isClientEffectsActive() {
        if (!SwordlightConfig.RUN_ON_CLIENT.get()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.getSingleplayerServer() == null;
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!isClientEffectsActive() || !event.getEntity().level().isClientSide()) {
            return;
        }
        BladeAttackResolver.recordSprintThrustIntent(event.getEntity());
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!isClientEffectsActive() || !event.getEntity().level().isClientSide()) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null || event.getSource().getEntity() != player) {
            return;
        }
        if (!event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            return;
        }
        LivingEntity target = event.getEntity();
        BladeEffectLogic.handleAttackHit(player, target, player.level());
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        BladeAttackResolver.clearPlayer(event.getEntity().getUUID());
    }
}
