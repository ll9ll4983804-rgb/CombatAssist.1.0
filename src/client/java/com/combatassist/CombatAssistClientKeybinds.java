package com.combatassist;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Registers the Combat Assist keys through Fabric API using KeyMappingHelper
 * for modern Minecraft versions.
 */
public class CombatAssistClientKeybinds implements ClientModInitializer {
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("combatassist", "combatassist"));

    public static KeyMapping toggleAutoMace;
    public static KeyMapping toggleAimbot;
    public static KeyMapping toggleAutoShield;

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
                new KeyMapping("key.combatassist.toggle_automace", GLFW.GLFW_KEY_R, CATEGORY));

        toggleAimbot = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.combatassist.toggle_aimbot", GLFW.GLFW_KEY_G, CATEGORY));

        toggleAutoShield = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.combatassist.toggle_autoshield", GLFW.GLFW_KEY_H, CATEGORY));
    }
}
