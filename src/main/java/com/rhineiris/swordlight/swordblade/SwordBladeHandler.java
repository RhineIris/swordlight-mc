package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.SwordlightMod;
import com.rhineiris.swordlight.config.SwordlightConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 服务端刀光（专用服 / 单人游戏内置服务端）。
 */
@Mod.EventBusSubscriber(modid = SwordlightMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SwordBladeHandler {
    private SwordBladeHandler() {}

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!SwordlightConfig.RUN_ON_SERVER.get() || event.getEntity().level().isClientSide()) {
            return;
        }
        BladeAttackResolver.recordSprintThrustIntent(event.getEntity());
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!SwordlightConfig.RUN_ON_SERVER.get() || event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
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
