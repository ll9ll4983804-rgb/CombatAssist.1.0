package com.combatassist.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;

public class AutoMaceController {
    private int previousSlot = -1;
    private boolean switchedForDrop = false;

    public void reset() {
        previousSlot = -1;
        switchedForDrop = false;
    }

    public void tick(MinecraftClient client, boolean enabled, double range, boolean restoreSlot) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null) {
            reset();
            return;
        }

        if (!enabled) {
            restoreIfNeeded(player, restoreSlot);
            reset();
            return;
        }

        boolean falling = !player.isOnGround() && player.getVelocity().y < -0.15;
        boolean hasTargetInRange = falling && hasLivingTargetNearby(client, player, range);

        int maceSlot = findMaceSlot(player);
        if (hasTargetInRange && maceSlot != -1) {
            int currentSlot = player.getInventory().selectedSlot;
            if (currentSlot != maceSlot) {
                if (!switchedForDrop) {
                    previousSlot = currentSlot;
                    switchedForDrop = true;
                }
                player.getInventory().selectedSlot = maceSlot;
            }
        } else if (switchedForDrop) {
            restoreIfNeeded(player, restoreSlot);
            reset();
        }
    }

    private void restoreIfNeeded(PlayerEntity player, boolean restoreSlot) {
        if (restoreSlot && switchedForDrop && previousSlot >= 0 && previousSlot < 9) {
            player.getInventory().selectedSlot = previousSlot;
        }
    }

    private int findMaceSlot(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.MACE)) {
                return i;
            }
        }
        return -1;
    }

    private boolean hasLivingTargetNearby(MinecraftClient client, PlayerEntity player, double range) {
        Box box = player.getBoundingBox().expand(range);
        for (Entity entity : client.world.getOtherEntities(player, box)) {
            if (entity instanceof LivingEntity living && living.isAlive() && !entity.isSpectator()) {
                return true;
            }
        }
        return false;
    }
}
