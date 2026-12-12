package com.combatassist.combat;

import com.combatassist.config.CombatAssistConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoMaceController {
    private static int attackCooldownTicks = 0;

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null) {
            attackCooldownTicks = 0;
            return;
        }

        if (attackCooldownTicks > 0) {
            attackCooldownTicks--;
        }

        CombatAssistConfig config = CombatAssistConfig.get();
        if (!config.autoMaceEnabled) {
            return;
        }

        LivingEntity target = AimbotController.getCurrentTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        double maxRange = config.targetRange;
        if (player.distanceToSqr(target) > maxRange * maxRange) {
            return;
        }

        boolean isFalling = !player.onGround()
                && player.getDeltaMovement().y < 0.0
                && player.fallDistance >= config.minFallDistanceForMace;

        if (!isFalling) {
            return;
        }

        if (config.autoSwitchToMace) {
            int maceSlot = findMaceHotbarSlot(player);
            if (maceSlot >= 0 && player.getInventory().getSelectedSlot() != maceSlot) {
                player.getInventory().setSelectedSlot(maceSlot);
            }
        }

        ItemStack heldItem = player.getMainHandItem();
        if (!heldItem.is(Items.MACE)) {
            return;
        }

        if (attackCooldownTicks <= 0 && player.getAttackStrengthScale(0.5f) >= 0.9f) {
            client.gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND);
            attackCooldownTicks = 4;
        }
    }

    private static int findMaceHotbarSlot(LocalPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.is(Items.MACE)) {
                return slot;
            }
        }
        return -1;
    }
}
