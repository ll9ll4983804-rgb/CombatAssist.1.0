package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class AimbotController {

    private static final double AIMBOT_RANGE = 3.0;
    private static final boolean PLAYERS_ONLY = false;
    private static final float AIMBOT_SPEED = 8.0f;

    private LivingEntity currentTarget;

    public void tick(Minecraft client, boolean enabled) {
        Player player = client.player;
        if (!enabled || player == null || client.level == null) {
            currentTarget = null;
            return;
        }

        List<LivingEntity> targets = client.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(AIMBOT_RANGE),
                entity -> entity != player
                        && entity.isAlive()
                        && !entity.isSpectator()
                        && (!PLAYERS_ONLY || entity instanceof Player)
        );

        currentTarget = targets.stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);

        if (currentTarget == null) {
            return;
        }

        Vec3 eyePos = player.getEyePosition(1.0f);
        Vec3 targetPos = currentTarget.getBoundingBox().getCenter();
        Vec3 delta = targetPos.subtract(eyePos);

        double horizDist = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float desiredPitch = (float) (-Math.toDegrees(Math.atan2(delta.y, horizDist)));

        float nextYaw = approachAngle(player.getYRot(), desiredYaw, AIMBOT_SPEED);
        float nextPitch = approachAngle(player.getXRot(), desiredPitch, AIMBOT_SPEED);

        player.setYRot(nextYaw);
        player.setXRot(nextPitch);
    }

    private float approachAngle(float current, float target, float maxStep) {
        float diff = wrapDegrees(target - current);
        if (Math.abs(diff) <= maxStep) {
            return target;
        }
        return current + Math.copySign(maxStep, diff);
    }

    private float wrapDegrees(float angle) {
        float wrapped = angle % 360.0f;
        if (wrapped >= 180.0f) {
            wrapped -= 360.0f;
        }
        if (wrapped < -180.0f) {
            wrapped += 360.0f;
        }
        return wrapped;
    }
}
