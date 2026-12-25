package com.combatassist.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AimbotController {
    private LivingEntity lockedTarget = null;

    public void reset() {
        lockedTarget = null;
    }

    public void tick(MinecraftClient client, boolean enabled, double range, float smoothFactor) {
        if (client == null) {
            reset();
            return;
        }

        PlayerEntity player = client.player;
        if (player == null || client.world == null) {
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

        Vec3d eyePos = player.getEyePos();
        Vec3d targetCenter = target.getBoundingBox().getCenter();
        Vec3d delta = targetCenter.subtract(eyePos);

        double horizontalDistance = Math.hypot(delta.x, delta.z);
        float targetYaw = (float) (MathHelper.atan2(delta.z, delta.x) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = (float) (-(MathHelper.atan2(delta.y, horizontalDistance) * (180.0 / Math.PI)));

        float clampedSmooth = MathHelper.clamp(smoothFactor, 0.05F, 1.0F);
        float nextYaw = smoothAngle(player.getYaw(), targetYaw, clampedSmooth);
        float nextPitch = MathHelper.lerp(clampedSmooth, player.getPitch(), targetPitch);

        player.setYaw(nextYaw);
        player.setPitch(nextPitch);
    }

    private LivingEntity selectTarget(MinecraftClient client, PlayerEntity player, double range) {
        double maxDistSq = range * range;

        if (isValidTarget(player, lockedTarget, maxDistSq)) {
            return lockedTarget;
        }

        Box searchBox = player.getBoundingBox().expand(range);
        LivingEntity bestTarget = null;
        double bestDistanceSq = Double.MAX_VALUE;

        for (Entity entity : client.world.getOtherEntities(player, searchBox)) {
            if (!(entity instanceof LivingEntity living) || !isValidTarget(player, living, maxDistSq)) {
                continue;
            }
            double distSq = player.squaredDistanceTo(living);
            if (distSq < bestDistanceSq) {
                bestDistanceSq = distSq;
                bestTarget = living;
            }
        }

        lockedTarget = bestTarget;
        return bestTarget;
    }

    private boolean isValidTarget(PlayerEntity player, LivingEntity entity, double maxDistSq) {
        if (entity == null || !entity.isAlive() || entity.isSpectator() || entity == player) {
            return false;
        }
        return player.squaredDistanceTo(entity) <= maxDistSq;
    }

    private float smoothAngle(float current, float target, float factor) {
        float delta = MathHelper.wrapDegrees(target - current);
        return current + delta * factor;
    }
}
