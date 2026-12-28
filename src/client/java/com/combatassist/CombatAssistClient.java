package com.combatassist;

import com.combatassist.combat.AimbotController;
import com.combatassist.combat.AutoMaceController;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class CombatAssistClient implements ClientModInitializer {
    public static final AimbotController AIMBOT = new AimbotController();
    public static final AutoMaceController AUTO_MACE = new AutoMaceController();

    private static KeyMapping aimbotKey;
    private static KeyMapping autoMaceKey;

    @Override
    public void onInitializeClient() {
        aimbotKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.aimbot",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyMapping.Category.MISC
        ));

        autoMaceKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.automace",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            while (aimbotKey.consumeClick()) {
                AIMBOT.toggle();
                client.player.displayClientMessage(
                        Component.literal("Aimbot: " + (AIMBOT.isEnabled() ? "ON" : "OFF")),
                        true
                );
            }

            while (autoMaceKey.consumeClick()) {
                AUTO_MACE.toggle();
                client.player.displayClientMessage(
                        Component.literal("AutoMace: " + (AUTO_MACE.isEnabled() ? "ON" : "OFF")),
                        true
                );
            }

            AIMBOT.tick(client, 4.5, 0.35F);
            AUTO_MACE.tick(client, 4.5, true);
        });
    }
}
