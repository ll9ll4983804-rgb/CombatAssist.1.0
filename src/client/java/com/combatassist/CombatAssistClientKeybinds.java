package com.combatassist;

import com.combatassist.config.CombatAssistConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class CombatAssistClientKeybinds implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("combatassist", "main")
    );

    private static KeyMapping toggleAimbotKey;
    private static KeyMapping toggleAutoMaceKey;
    private static KeyMapping reloadConfigKey;

    @Override
    public void onInitializeClient() {
        toggleAimbotKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.combatassist.toggle_aimbot",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                CATEGORY
        ));

        toggleAutoMaceKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.combatassist.toggle_auto_mace",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_J,
                CATEGORY
        ));

        reloadConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.combatassist.reload_config",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_K,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            CombatAssistConfig config = CombatAssistConfig.get();

            while (toggleAimbotKey.consumeClick()) {
                config.toggleAimbot();
                client.player.sendSystemMessage(
                        Component.literal("Aimbot: " + (config.aimbotEnabled ? "ON" : "OFF"))
                );
            }

            while (toggleAutoMaceKey.consumeClick()) {
                config.toggleAutoMace();
                client.player.sendSystemMessage(
                        Component.literal("AutoMace: " + (config.autoMaceEnabled ? "ON" : "OFF"))
                );
            }

            while (reloadConfigKey.consumeClick()) {
                CombatAssistConfig.load();
                client.player.sendSystemMessage(Component.literal("Config reloaded"));
            }
        });
    }
}
