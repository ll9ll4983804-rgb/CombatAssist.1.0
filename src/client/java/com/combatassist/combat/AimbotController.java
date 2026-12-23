package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public final class AutoMaceController {
    private static final double DETECT_RANGE = 4.0;
    private static final double STRIKE_RANGE = 3.0;
    private static final float MIN_FALL_DISTANCE = 1.5f;
    private static final int RETURN_DELAY_TICKS = 3;

    private static boolean pendingStrike = false;
    private static int previousSlot = -1;
    private static int returnTicksRemaining = 0;

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null) {
            resetState();
            return;
        }

        Inventory inventory = player.getInventory();

        if (returnTicksRemaining > 0) {
            returnTicksRemaining--;
            if (returnTicksRemaining == 0) {
                restorePreviousSlot(inventory);
            }
        }

        if (player.onGround() || player.isFallFlying() || player.fallDistance < MIN_FALL_DISTANCE) {
            pendingStrike = false;
            return;
        }

        Optional<LivingEntity> targetOpt = findBestTarget(player, DETECT_RANGE);
        if (targetOpt.isEmpty()) {
            pendingStrike = false;
            return;
        }

        int maceSlot = findMaceSlot(inventory);
        if (maceSlot == -1 && !player.getMainHandItem().is(Items.MACE)) {
            pendingStrike = false;
            return;
        }

        if (maceSlot != -1 && inventory.getSelectedSlot() != maceSlot) {
            if (previousSlot == -1) {
                previousSlot = inventory.getSelectedSlot();
            }
            inventory.setSelectedSlot(maceSlot);
        }

        if (!player.getMainHandItem().is(Items.MACE)) {
            pendingStrike = false;
            return;
        }

        LivingEntity target = targetOpt.get();
        Vec3 eyePos = player.getEyePosition();
        Vec3 aimPoint = closestPointOnBox(eyePos, target.getBoundingBox());

        lookAt(player, eyePos, aimPoint);
        pendingStrike = true;

        double distanceToTarget = player.distanceTo(target);
        float cooldown = player.getAttackStrengthScale(0.0f);

        if (pendingStrike && distanceToTarget <= STRIKE_RANGE && cooldown >= 0.0f) {
            client.gameMode.attack(player, target);
            pendingStrike = false;
            returnTicksRemaining = RETURN_DELAY_TICKS;
        }
    }

    private static int findMaceSlot(Inventory inventory) {
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).is(Items.MACE)) {
                return slot;
            }
        }
        return -1;
    }

    private static void restorePreviousSlot(Inventory inventory) {
        if (previousSlot >= 0 && previousSlot < 9 && inventory.getSelectedSlot() != previousSlot) {
            inventory.setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }

    private static void resetState() {
        pendingStrike = false;
        previousSlot = -1;
        returnTicksRemaining = 0;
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
