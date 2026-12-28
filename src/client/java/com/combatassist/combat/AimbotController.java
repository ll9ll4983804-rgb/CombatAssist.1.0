package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AimbotController {
    private LivingEntity lockedTarget = null;

    public void reset() {
        lockedTarget = null;
    }

    public void tick(Minecraft client, boolean enabled, double range, float smoothFactor) {
        if (client == null) {
            reset();
            return;
        }

        Player player = client.player;
        if (player == null || client.level == null) {
            reset();
            return;
        }

        if (!enabled) {
            reset();
            return;
        }

        double effectiveRange = range > 0.0 ? range : 4.5;
        LivingEntity target = selectTarget(client, player, effectiveRange);
        if (target == null) {
            return;
        }

        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 targetCenter = target.getBoundingBox().getCenter();
        Vec3 delta = targetCenter.subtract(eyePos);

        double horizontalDistance = Math.hypot(delta.x, delta.z);
        float targetYaw = (float) (Mth.atan2(delta.z, delta.x) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = (float) (-(Mth.atan2(delta.y, horizontalDistance) * (180.0 / Math.PI)));

        float clampedSmooth = clamp(smoothFactor, 0.05F, 1.0F);
        float nextYaw = smoothAngle(player.getYRot(), targetYaw, clampedSmooth);
        float nextPitch = Mth.lerp(clampedSmooth, player.getXRot(), targetPitch);

        player.setYRot(nextYaw);
        player.setXRot(nextPitch);
    }

    private LivingEntity selectTarget(Minecraft client, Player player, double range) {
        double maxDistSq = range * range;

        if (isValidTarget(player, lockedTarget, maxDistSq)) {
            return lockedTarget;
        }

        AABB searchBox = player.getBoundingBox().inflate(range);
        LivingEntity bestTarget = null;
        double bestDistanceSq = Double.MAX_VALUE;

        for (LivingEntity living : player.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (!isValidTarget(player, living, maxDistSq)) {
                continue;
            }
            double distSq = player.distanceToSqr(living);
            if (distSq < bestDistanceSq) {
                bestDistanceSq = distSq;
                bestTarget = living;
            }
        }

        lockedTarget = bestTarget;
        return bestTarget;
    }

    private boolean isValidTarget(Player player, LivingEntity entity, double maxDistSq) {
        if (entity == null || !entity.isAlive() || entity.isSpectator() || entity == player) {
            return false;
        }
        return player.distanceToSqr(entity) <= maxDistSq;
    }

    private float smoothAngle(float current, float target, float factor) {
        float delta = Mth.wrapDegrees(target - current);
        return current + delta * factor;
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
