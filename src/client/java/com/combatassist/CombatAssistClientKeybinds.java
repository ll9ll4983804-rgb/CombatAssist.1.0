package com.combatassist;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class CombatAssistClientKeybinds {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category("key.categories.combatassist");

    public static KeyMapping toggleAutoMace;
    public static KeyMapping toggleAimbot;
    public static KeyMapping toggleAutoShield;

    public void onInitializeClient() {
        register();
    }

    public static void register() {
        toggleAutoMace = new KeyMapping(
                "key.combatassist.toggle_automace",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        );

        toggleAimbot = new KeyMapping(
                "key.combatassist.toggle_aimbot",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY
        );

        toggleAutoShield = new KeyMapping(
                "key.combatassist.toggle_autoshield",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY
        );

        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null) {
            List<KeyMapping> keys = new ArrayList<>(Arrays.asList(mc.options.keyMappings));
            addIfMissing(keys, toggleAutoMace);
            addIfMissing(keys, toggleAimbot);
            addIfMissing(keys, toggleAutoShield);
            mc.options.keyMappings = keys.toArray(new KeyMapping[0]);
        }
    }

    private static void addIfMissing(List<KeyMapping> keys, KeyMapping mapping) {
        if (!keys.contains(mapping)) {
            keys.add(mapping);
        }
    }
}
