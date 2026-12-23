package com.combatassist;

import com.combatassist.combat.AimbotController;
import com.combatassist.combat.AutoMaceController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CombatAssistClient implements ClientModInitializer {

    public static final String MOD_ID = "combatassist";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final AimbotController AIMBOT_CONTROLLER = new AimbotController();
    private static final AutoMaceController AUTO_MACE_CONTROLLER = new AutoMaceController();

    public static boolean aimbotEnabled = true;
    public static boolean autoMaceEnabled = true;

    @Override
    public void onInitializeClient() {
        CombatAssistClientKeybinds.register();

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        LOGGER.info("CombatAssist client initialized.");
    }

    private void onClientTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            return;
        }

        AIMBOT_CONTROLLER.tick(client, aimbotEnabled);
        AUTO_MACE_CONTROLLER.tick(client, autoMaceEnabled);
    }
}
