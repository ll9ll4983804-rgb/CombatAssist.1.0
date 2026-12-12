package com.combatassist;

import com.combatassist.config.CombatAssistConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class CombatAssistClientKeybinds implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.combatassist";

    private static KeyMapping toggleAimbotKey;
    private static KeyMapping toggleAutoMaceKey;
    private static KeyMapping reloadConfigKey;

    @Override
    public void onInitializeClient() {
        toggleAimbotKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.toggle_aimbot",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));

        toggleAutoMaceKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.toggle_auto_mace",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));

        reloadConfigKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.reload_config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            CombatAssistConfig config = CombatAssistConfig.get();

            while (toggleAimbotKey.consumeClick()) {
                config.toggleAimbot();
                client.player.displayClientMessage(
                        Component.literal("Aimbot: " + (config.aimbotEnabled ? "ON" : "OFF")),
                        true
                );
            }

            while (toggleAutoMaceKey.consumeClick()) {
                config.toggleAutoMace();
                client.player.displayClientMessage(
                        Component.literal("AutoMace: " + (config.autoMaceEnabled ? "ON" : "OFF")),
                        true
                );
            }

            while (reloadConfigKey.consumeClick()) {
                CombatAssistConfig.load();
                client.player.displayClientMessage(
                        Component.literal("Config reloaded"),
                        true
                );
            }
        });
    }
}
