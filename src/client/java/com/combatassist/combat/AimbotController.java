package com.combatassist.combat;

import com.combatassist.CombatAssistClientKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public class AimbotController {

    private static final double AIMBOT_RANGE = 3.0;
    private static final boolean PLAYERS_ONLY = false;
    private static final float AIMBOT_SPEED = 8.0f;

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

        LivingEntity target = findBestTarget(player);
        currentTarget = target;
        if (target == null) {
            return;
        }

        smoothAimAt(player, target);
    }

    private static LivingEntity findBestTarget(LocalPlayer player) {
        double maxRangeSq = AIMBOT_RANGE * AIMBOT_RANGE;
        Vec3 eyePos = player.getEyePosition(1.0f);

        return player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(AIMBOT_RANGE),
                        entity -> isValidTarget(player, entity, eyePos, maxRangeSq)
                ).stream()
                .min(Comparator.comparingDouble((LivingEntity entity) -> entity.distanceToSqr(player)))
                .orElse(null);
    }

    private static boolean isValidTarget(LocalPlayer player, LivingEntity entity, Vec3 eyePos, double maxRangeSq) {
        if (entity == player || !entity.isAlive() || entity.isSpectator()) {
            return false;
        }
        if (PLAYERS_ONLY && !(entity instanceof Player)) {
            return false;
        }
        if (entity.distanceToSqr(eyePos) > maxRangeSq) {
            return false;
        }
        return player.hasLineOfSight(entity);
    }

    private static void smoothAimAt(LocalPlayer player, LivingEntity target) {
        Vec3 eyePos = player.getEyePosition(1.0f);
        Vec3 targetPos = target.position().add(0.0, target.getBbHeight() * 0.65, 0.0);
        Vec3 delta = targetPos.subtract(eyePos);

        double horizontalDist = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0f);
        float desiredPitch = (float) (-Math.toDegrees(Math.atan2(delta.y, horizontalDist)));

        float yawDiff = Mth.wrapDegrees(desiredYaw - player.getYRot());
        float pitchDiff = Mth.wrapDegrees(desiredPitch - player.getXRot());

        float yawStep = clamp(yawDiff, -AIMBOT_SPEED, AIMBOT_SPEED);
        float pitchStep = clamp(pitchDiff, -AIMBOT_SPEED, AIMBOT_SPEED);

        player.setYRot(player.getYRot() + yawStep);
        player.setXRot(clamp(player.getXRot() + pitchStep, -90.0f, 90.0f));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
