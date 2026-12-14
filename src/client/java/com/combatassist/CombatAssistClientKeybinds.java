package com.combatassist;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class CombatAssistClientKeybinds {
    public static final String CATEGORY = "key.categories.combatassist";

    public static KeyMapping toggleAutoMace;
    public static KeyMapping toggleAimbot;
    public static KeyMapping toggleAutoShield;

    public static void register() {
        toggleAutoMace = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.toggle_automace",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));

        toggleAimbot = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.toggle_aimbot",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY
        ));

        toggleAutoShield = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.combatassist.toggle_autoshield",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY
        ));
    }
}
