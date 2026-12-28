package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AimbotController {
    private static final double DEFAULT_RANGE = 4.5;
    private static final float MIN_SMOOTH = 0.05F;
    private static final float MAX_SMOOTH = 1.0F;

    private boolean enabled = false;
    private LivingEntity lockedTarget = null;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    public void reset() {
        lockedTarget = null;
    }

    public void tick(Minecraft client, double range, float smoothFactor) {
        tick(client, this.enabled, range, smoothFactor);
    }

    public void tick(Minecraft client, boolean enabled, double range, float smoothFactor) {
        this.enabled = enabled;

        if (client == null || client.player == null || client.level == null) {
            reset();
            return;
        }

        if (!enabled) {
            reset();
            return;
        }

        Player player = client.player;
        double effectiveRange = range > 0.0 ? range : DEFAULT_RANGE;
        LivingEntity target = selectTarget(player, effectiveRange);
        if (target == null) {
            return;
        }

        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 targetPos = target.getBoundingBox().getCenter();
        Vec3 delta = targetPos.subtract(eyePos);

        double horizontalDistance = Math.hypot(delta.x, delta.z);
        if (horizontalDistance < 1.0E-4) {
            return;
        }

        float targetYaw = (float) (Mth.atan2(delta.z, delta.x) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = Math.clamp(
                (float) (-(Mth.atan2(delta.y, horizontalDistance) * (180.0 / Math.PI))),
                -90.0F,
                90.0F
        );

        float clampedSmooth = Math.clamp(smoothFactor, MIN_SMOOTH, MAX_SMOOTH);
        float nextYaw = smoothAngle(player.getYRot(), targetYaw, clampedSmooth);
        float nextPitch = smoothAngle(player.getXRot(), targetPitch, clampedSmooth);

        applyRotation(player, nextYaw, nextPitch);
    }

    private void applyRotation(Player player, float yaw, float pitch) {
        player.yRotO = player.getYRot();
        player.xRotO = player.getXRot();
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.yHeadRotO = player.yHeadRot;
        player.yHeadRot = yaw;
    }

    private LivingEntity selectTarget(Player player, double range) {
        double maxDistSq = range * range;

        if (isValidTarget(player, lockedTarget, maxDistSq) && player.hasLineOfSight(lockedTarget)) {
            return lockedTarget;
        }

        AABB searchBox = player.getBoundingBox().inflate(range);
        LivingEntity bestTarget = null;
        double bestDistanceSq = Double.MAX_VALUE;

        for (LivingEntity living : player.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (!isValidTarget(player, living, maxDistSq) || !player.hasLineOfSight(living)) {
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
}
