package com.combatassist.combat;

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

        aimAtEntity(player, target, config.aimSpeedDegPerTick);
    }

    private static LivingEntity findBestTarget(LocalPlayer player, CombatAssistConfig config) {
        double maxRange = config.targetRange;
        double maxRangeSq = maxRange * maxRange;

        return clientLevelEntities(player).stream()
                .filter(entity -> entity != player)
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(LivingEntity::isAlive)
                .filter(entity -> !entity.isSpectator())
                .filter(entity -> !(entity instanceof Player p && p.isCreative()))
                .filter(entity -> player.distanceToSqr(entity) <= maxRangeSq)
                .filter(entity -> !config.requireLineOfSight || player.hasLineOfSight(entity))
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }

    private static java.util.List<net.minecraft.world.entity.Entity> clientLevelEntities(LocalPlayer player) {
        return player.level().getEntities(
                player,
                player.getBoundingBox().inflate(CombatAssistConfig.get().targetRange + 1.0)
        );
    }

    private static void aimAtEntity(LocalPlayer player, LivingEntity target, float maxStepDeg) {
        Vec3 eyePos = player.getEyePosition(1.0f);
        Vec3 targetPos = target.position().add(0.0, target.getBbHeight() * 0.65, 0.0);
        Vec3 delta = targetPos.subtract(eyePos);

        double horizDist = Math.hypot(delta.x, delta.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float desiredPitch = (float) (-Math.toDegrees(Math.atan2(delta.y, horizDist)));

        float currentYaw = player.getYRot();
        float currentPitch = player.getXRot();

        float yawDiff = Mth.wrapDegrees(desiredYaw - currentYaw);
        float pitchDiff = Mth.wrapDegrees(desiredPitch - currentPitch);

        float clampedYawStep = clamp(yawDiff, -maxStepDeg, maxStepDeg);
        float clampedPitchStep = clamp(pitchDiff, -maxStepDeg, maxStepDeg);

        player.setYRot(currentYaw + clampedYawStep);
        player.setXRot(clamp(currentPitch + clampedPitchStep, -90.0f, 90.0f));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
