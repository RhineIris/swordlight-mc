package com.rhineiris.swordlight.swordblade;

import com.rhineiris.swordlight.api.BladeAttackType;
import com.rhineiris.swordlight.config.SwordlightConfig;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** 判定突刺 / 竖劈 / 斩击，并记录疾跑突刺意图。 */
public final class BladeAttackResolver {
    private static final Set<UUID> PENDING_SPRINT_THRUST = new HashSet<>();

    private BladeAttackResolver() {}

    public static void recordSprintThrustIntent(Player player) {
        if (BladePaletteRegistry.resolve(player.getMainHandItem()).isEmpty()) {
            return;
        }
        float threshold = SwordlightConfig.REQUIRE_FULL_CHARGE.get() ? 0.9999f : 0.75f;
        if (player.getAttackStrengthScale(0.5f) >= threshold && player.isSprinting()) {
            PENDING_SPRINT_THRUST.add(player.getUUID());
        }
    }

    public static BladeAttackType resolve(Player player, boolean sprintingAtHit) {
        if (consumeSprintThrust(player) || sprintingAtHit) {
            return BladeAttackType.THRUST;
        }
        if (isJumpCrit(player)) {
            return BladeAttackType.SMASH;
        }
        return BladeAttackType.SWEEP;
    }

    public static boolean isFullCharge(Player player) {
        if (!SwordlightConfig.REQUIRE_FULL_CHARGE.get()) {
            return player.getAttackStrengthScale(0.5f) >= 0.75f;
        }
        return player.getAttackStrengthScale(0.5f) >= 0.9999f;
    }

    public static void clearPlayer(UUID id) {
        PENDING_SPRINT_THRUST.remove(id);
    }

    private static boolean consumeSprintThrust(Player player) {
        return PENDING_SPRINT_THRUST.remove(player.getUUID());
    }

    private static boolean isJumpCrit(Player player) {
        return !player.onGround()
                && player.fallDistance > 0.0F
                && !player.isInWater()
                && !player.isInLava()
                && !player.onClimbable()
                && !player.isPassenger()
                && !player.hasEffect(MobEffects.BLINDNESS);
    }
}
