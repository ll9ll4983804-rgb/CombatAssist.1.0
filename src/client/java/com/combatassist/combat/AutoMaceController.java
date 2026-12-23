package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class AutoMaceController {

    private static final double TRIGGER_DISTANCE = 1.5;
    private static final double MIN_FALL_DISTANCE = 1.2;

    private int previousSlot = -1;
    private int revertTicks = 0;

    public void tick(Minecraft client, boolean enabled) {
        Player player = client.player;
        if (!enabled || player == null || client.level == null) {
            restoreIfNeeded(player);
            return;
        }

        if (revertTicks > 0) {
            revertTicks--;
            if (revertTicks == 0) {
                restoreIfNeeded(player);
            }
        }

        if (shouldSwapToMace(player, client)) {
            int maceSlot = findMaceSlot(player.getInventory());
            if (maceSlot != -1) {
                Inventory inv = player.getInventory();
                if (previousSlot == -1 && inv.getSelectedSlot() != maceSlot) {
                    previousSlot = inv.getSelectedSlot();
                }
                inv.setSelectedSlot(maceSlot);
                revertTicks = 6;
            }
        }
    }

    private boolean shouldSwapToMace(Player player, Minecraft client) {
        if (player.onGround() || player.isFallFlying() || player.onClimbable() || player.isInWater()) {
            return false;
        }

        double vy = player.getDeltaMovement().y;
        if (vy > -0.25 || player.fallDistance < MIN_FALL_DISTANCE) {
            return false;
        }

        AABB box = player.getBoundingBox().inflate(TRIGGER_DISTANCE);
        List<LivingEntity> targets = client.level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> entity.isAlive() && entity != player && !entity.isSpectator()
        );

        if (targets.isEmpty()) {
            return false;
        }

        for (LivingEntity target : targets) {
            double dist = player.distanceTo(target);
            boolean belowOrNear = target.getY() <= player.getY() + 0.75;
            if (dist <= TRIGGER_DISTANCE && belowOrNear) {
                return true;
            }
        }
        return false;
    }

    private int findMaceSlot(Inventory inv) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.MACE)) {
                return i;
            }
        }
        return -1;
    }

    private void restoreIfNeeded(Player player) {
        if (player != null && previousSlot != -1) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        revertTicks = 0;
    }
}
