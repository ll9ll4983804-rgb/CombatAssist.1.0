package com.combatassist.combat;

import com.combatassist.CombatAssistClientKeybinds;
import com.combatassist.config.CombatAssistConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public class AimbotController {

    private static LivingEntity currentTarget;

    public static LivingEntity getCurrentTarget() {
        return currentTarget;
    }

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            currentTarget = null;
            return;
        }

        if (!CombatAssistClientKeybinds.aimbotEnabled) {
            currentTarget = null;
            return;
        }

        CombatAssistConfig config = CombatAssistConfig.get();
        if (!config.aimbotEnabled) {
            currentTarget = null;
            return;
        }

        LivingEntity target = findBestTarget(player, config);
        currentTarget = target;
        if (target == null) {
            return;
        }

        smoothAimAt(player, target, config);
    }

    private static LivingEntity findBestTarget(LocalPlayer player, CombatAssistConfig config) {
        double maxRangeSq = config.aimbotRange * config.aimbotRange;
        Vec3 eyePos = player.getEyePosition(1.0f);

        return player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(config.aimbotRange),
                        entity -> isValidTarget(player, entity, eyePos, maxRangeSq, config)
                ).stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .orElse(null);
    }

    private static boolean isValidTarget(LocalPlayer player, LivingEntity entity, Vec3 eyePos,
                                         double maxRangeSq, CombatAssistConfig config) {
        if (entity == player || !entity.isAlive() || entity.isSpectator()) {
            return false;
        }
        if (config.playersOnly && !(entity instanceof Player)) {
            return false;
        }
        if (entity.distanceToSqr(eyePos) > maxRangeSq) {
            return false;
        }
        return player.hasLineOfSight(entity);
    }

    private static void smoothAimAt(LocalPlayer player, LivingEntity target, CombatAssistConfig config) {
        Vec3 eyePos = player.getEyePosition(1.0f);
        Vec3 targetPos = target.position().add(0.0, target.getBbHeight() * 0.65, 0.0);
        Vec3 delta = targetPos.subtract(eyePos);

        double horizontalDist = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0f);
        float desiredPitch = (float) (-Math.toDegrees(Math.atan2(delta.y, horizontalDist)));

        float yawDiff = Mth.wrapDegrees(desiredYaw - player.getYRot());
        float pitchDiff = Mth.wrapDegrees(desiredPitch - player.getXRot());

        float maxStep = config.aimbotSpeed;
        float yawStep = Mth.clamp(yawDiff, -maxStep, maxStep);
        float pitchStep = Mth.clamp(pitchDiff, -maxStep, maxStep);

        player.setYRot(player.getYRot() + yawStep);
        player.setXRot(Mth.clamp(player.getXRot() + pitchStep, -90.0f, 90.0f));
    }
}
