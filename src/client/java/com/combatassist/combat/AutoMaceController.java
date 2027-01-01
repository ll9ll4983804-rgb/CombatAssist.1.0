package com.combatassist.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

public class AutoMaceController {
    private static final double DEFAULT_RANGE = 4.5;
    private static final int REVERT_DELAY_TICKS = 6;
    private static final int ATTACK_COOLDOWN_TICKS = 2;
    private static final float MIN_FALL_DISTANCE = 1.6F;

    private boolean enabled = false;
    private int previousSlot = -1;
    private boolean swappedToMace = false;
    private int revertCountdown = 0;
    private int attackCooldown = 0;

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
        previousSlot = -1;
        swappedToMace = false;
        revertCountdown = 0;
        attackCooldown = 0;
    }

    public void tick(Minecraft client, double range, boolean restoreSlot) {
        tick(client, this.enabled, range, restoreSlot);
    }

    public void tick(Minecraft client, boolean enabled, double range, boolean restoreSlot) {
        this.enabled = enabled;

        if (attackCooldown > 0) {
            attackCooldown--;
        }

        if (client == null || client.player == null || client.level == null || client.gameMode == null) {
            reset();
            return;
        }

        Player player = client.player;
        if (!enabled) {
            restoreSlotIfNeeded(player, restoreSlot);
            reset();
            return;
        }

        double effectiveRange = range > 0.0 ? range : DEFAULT_RANGE;
        int maceSlot = findMaceSlot(player);
        LivingEntity target = findTargetInRange(player, effectiveRange);
        boolean shouldSwap = maceSlot != -1 && canTriggerMace(player) && target != null;

        if (shouldSwap) {
            int currentSlot = player.getInventory().getSelectedSlot();
            if (currentSlot != maceSlot && !swappedToMace) {
                previousSlot = currentSlot;
                swappedToMace = true;
            }
            player.getInventory().setSelectedSlot(maceSlot);
            revertCountdown = REVERT_DELAY_TICKS;

            if (attackCooldown == 0 && player.hasLineOfSight(target)) {
                client.gameMode.attack(player, target);
                attackCooldown = ATTACK_COOLDOWN_TICKS;
            }
            return;
        }

        if (swappedToMace) {
            if (revertCountdown > 0) {
                revertCountdown--;
                return;
            }
            restoreSlotIfNeeded(player, restoreSlot);
            previousSlot = -1;
            swappedToMace = false;
            revertCountdown = 0;
        }
    }

    private boolean canTriggerMace(Player player) {
        boolean holdingWindCharge = player.getMainHandItem().is(Items.WIND_CHARGE)
                || player.getOffhandItem().is(Items.WIND_CHARGE);

        boolean highEnoughFall = !player.onGround()
                && !player.isInWater()
                && !player.onClimbable()
                && !player.isPassenger()
                && player.fallDistance >= MIN_FALL_DISTANCE
                && player.getDeltaMovement().y < -0.15;

        return highEnoughFall || holdingWindCharge;
    }

    private LivingEntity findTargetInRange(Player player, double range) {
        AABB searchBox = player.getBoundingBox().inflate(range);
        LivingEntity best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (LivingEntity living : player.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (living == player || !living.isAlive() || living.isSpectator()) {
                continue;
            }
            double distSq = player.distanceToSqr(living);
            if (distSq <= range * range && distSq < bestDistSq) {
                bestDistSq = distSq;
                best = living;
            }
        }
        return best;
    }

    private int findMaceSlot(Player player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(Items.MACE)) {
                return slot;
            }
        }
        return -1;
    }

    private void restoreSlotIfNeeded(Player player, boolean restoreSlot) {
        if (restoreSlot && swappedToMace && previousSlot >= 0 && previousSlot < 9) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
    }
}
