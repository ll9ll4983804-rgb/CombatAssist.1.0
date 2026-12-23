package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public final class AimbotController {
    private static final double RANGE = 3.0;

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            return;
        }

        Optional<LivingEntity> targetOpt = findBestTarget(player, RANGE);
        if (targetOpt.isEmpty()) {
            return;
        }

        LivingEntity target = targetOpt.get();
        Vec3 eyePos = player.getEyePosition();
        Vec3 aimPoint = closestPointOnBox(eyePos, target.getBoundingBox());
        lookAt(player, eyePos, aimPoint);
    }

    private static Optional<LivingEntity> findBestTarget(LocalPlayer player, double maxRange) {
        AABB searchBox = player.getBoundingBox().inflate(maxRange);
        return player.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.isAlive()
                        && entity != player
                        && !entity.isSpectator()
                        && player.hasLineOfSight(entity)
                        && player.distanceTo(entity) <= maxRange
        ).stream().min(Comparator.comparingDouble(player::distanceTo));
    }

    private static Vec3 closestPointOnBox(Vec3 from, AABB box) {
        double x = clamp(from.x, box.minX, box.maxX);
        double y = clamp(from.y, box.minY + (box.maxY - box.minY) * 0.5, box.maxY);
        double z = clamp(from.z, box.minZ, box.maxZ);
        return new Vec3(x, y, z);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void lookAt(LocalPlayer player, Vec3 eyePos, Vec3 targetPos) {
        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float targetPitch = (float) (-(Mth.atan2(dy, horizontalDist) * (180.0 / Math.PI)));

        player.setYRot(targetYaw);
        player.setXRot(targetPitch);
    }
}
