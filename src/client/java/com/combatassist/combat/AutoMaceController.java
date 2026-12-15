package com.combatassist.combat;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.Optional;

public final class AutoMaceController {
    private static final double DETECT_RANGE = 4.0;
    private static final double STRIKE_RANGE = 3.0;
    private static final float MIN_FALL_DISTANCE = 1.5f;

    private static boolean pendingStrike = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AutoMaceController::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) {
            pendingStrike = false;
            return;
        }

        if (player.isOnGround() || player.isFallFlying() || !player.getMainHandStack().isOf(Items.MACE)) {
            pendingStrike = false;
            return;
        }

        if (player.fallDistance < MIN_FALL_DISTANCE) {
            pendingStrike = false;
            return;
        }

        Optional<LivingEntity> targetOpt = findBestTarget(player, DETECT_RANGE);
        if (targetOpt.isEmpty()) {
            pendingStrike = false;
            return;
        }

        LivingEntity target = targetOpt.get();
        Vec3d eyePos = player.getEyePos();
        Vec3d aimPoint = closestPointOnBox(eyePos, target.getBoundingBox());

        lookAt(player, eyePos, aimPoint);
        pendingStrike = true;

        double distanceToTarget = player.distanceTo(target);
        float cooldown = player.getAttackCooldownProgress(0.0f);

        if (pendingStrike && distanceToTarget <= STRIKE_RANGE && cooldown >= 0.98f) {
            client.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
            pendingStrike = false;
        }
    }

    private static Optional<LivingEntity> findBestTarget(ClientPlayerEntity player, double maxRange) {
        Box searchBox = player.getBoundingBox().expand(maxRange);
        return player.getWorld().getEntitiesByClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.isAlive()
                        && entity != player
                        && !entity.isSpectator()
                        && player.canSee(entity)
                        && player.distanceTo(entity) <= maxRange
        ).stream().min(Comparator.comparingDouble(player::distanceTo));
    }

    private static Vec3d closestPointOnBox(Vec3d from, Box box) {
        double x = MathHelper.clamp(from.x, box.minX, box.maxX);
        double y = MathHelper.clamp(from.y, box.minY + (box.maxY - box.minY) * 0.5, box.maxY);
        double z = MathHelper.clamp(from.z, box.minZ, box.maxZ);
        return new Vec3d(x, y, z);
    }

    private static void lookAt(ClientPlayerEntity player, Vec3d eyePos, Vec3d targetPos) {
        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float targetPitch = (float) (-(MathHelper.atan2(dy, horizontalDist) * (180.0 / Math.PI)));

        player.setYaw(targetYaw);
        player.setPitch(targetPitch);
    }
}
