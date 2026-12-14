package com.combatassist;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CombatAssistClientKeybinds {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath("combatassist", "combatassist")
    );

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
        if (mc != null && mc.options != null && mc.options.keyMappings != null) {
            List<KeyMapping> keys = new ArrayList<>(Arrays.asList(mc.options.keyMappings));
            if (!keys.contains(toggleAutoMace)) {
                keys.add(toggleAutoMace);
            }
            if (!keys.contains(toggleAimbot)) {
                keys.add(toggleAimbot);
            }
            if (!keys.contains(toggleAutoShield)) {
                keys.add(toggleAutoShield);
            }
            try {
                java.lang.reflect.Field field = mc.options.getClass().getField("keyMappings");
                field.set(mc.options, keys.toArray(new KeyMapping[0]));
            } catch (Exception ignored) {
            }
        }
    }
}
