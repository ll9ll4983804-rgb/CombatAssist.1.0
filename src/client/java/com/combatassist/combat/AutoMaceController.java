package com.combatassist.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;

public class AutoMaceController {
    private static final double DEFAULT_RANGE = 4.0;
    private static final int REVERT_DELAY_TICKS = 6;

    private int previousSlot = -1;
    private boolean swappedToMace = false;
    private int revertCountdown = 0;

    public void reset() {
        previousSlot = -1;
        swappedToMace = false;
        revertCountdown = 0;
    }

    public void tick(MinecraftClient client, boolean enabled, double range, boolean restoreSlot) {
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
            restoreSlotIfNeeded(player, restoreSlot);
            reset();
            return;
        }

        double effectiveRange = range > 0.0 ? range : DEFAULT_RANGE;
        int maceSlot = findMaceSlot(player);
        boolean shouldSwap = maceSlot != -1
                && isFallingForMace(player)
                && hasTargetInRange(client, player, effectiveRange);

        if (shouldSwap) {
            int currentSlot = player.getInventory().selectedSlot;
            if (currentSlot != maceSlot && !swappedToMace) {
                previousSlot = currentSlot;
                swappedToMace = true;
            }
            player.getInventory().selectedSlot = maceSlot;
            revertCountdown = REVERT_DELAY_TICKS;
            return;
        }

        if (swappedToMace) {
            if (revertCountdown > 0) {
                revertCountdown--;
                return;
            }
            restoreSlotIfNeeded(player, restoreSlot);
            reset();
        }
    }

    private boolean isFallingForMace(PlayerEntity player) {
        return !player.isOnGround() && !player.isGliding() && player.getVelocity().y < -0.15;
    }

    private boolean hasTargetInRange(MinecraftClient client, PlayerEntity player, double range) {
        Box searchBox = player.getBoundingBox().expand(range);
        for (Entity entity : client.world.getOtherEntities(player, searchBox)) {
            if (entity instanceof LivingEntity living && living.isAlive() && !entity.isSpectator()) {
                return true;
            }
        }
        return false;
    }

    private int findMaceSlot(PlayerEntity player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isOf(Items.MACE)) {
                return slot;
            }
        }
        return -1;
    }

    private void restoreSlotIfNeeded(PlayerEntity player, boolean restoreSlot) {
        if (restoreSlot && swappedToMace && previousSlot >= 0 && previousSlot < 9) {
            player.getInventory().selectedSlot = previousSlot;
        }
    }
}
