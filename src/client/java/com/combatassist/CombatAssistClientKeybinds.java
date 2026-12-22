package com.combatassist;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class CombatAssistClientKeybinds implements ClientModInitializer {
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("combatassist", "combatassist"));

    public static KeyMapping toggleAutoMace;
    public static KeyMapping toggleAimbot;
    public static KeyMapping toggleAutoShield;

    public static boolean aimbotEnabled = false;

    private static boolean registered = false;

    @Override
    public void onInitializeClient() {
        register();
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;

        toggleAutoMace = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.combatassist.toggle_automace", InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_R, CATEGORY));

        toggleAimbot = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.combatassist.toggle_aimbot", InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_G, CATEGORY));

        toggleAutoShield = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.combatassist.toggle_autoshield", InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_H, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleAimbot.consumeClick()) {
                aimbotEnabled = !aimbotEnabled;
                if (client.player != null) {
                    client.player.sendSystemMessage(
                            Component.literal("Aimbot: " + (aimbotEnabled ? "ON" : "OFF"))
                    );
                }
            }
        });
    }
}
