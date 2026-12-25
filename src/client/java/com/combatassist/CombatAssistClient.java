package com.combatassist;

import com.combatassist.combat.AimbotController;
import com.combatassist.combat.AutoMaceController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CombatAssistClient implements ClientModInitializer {
    public static final String MOD_ID = "combatassist";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final AimbotController aimbotController = new AimbotController();
    private static final AutoMaceController autoMaceController = new AutoMaceController();

    public static boolean aimbotEnabled = false;
    public static boolean autoMaceEnabled = false;

    @Override
    public void onInitializeClient() {
        LOGGER.info("CombatAssist Client initialized.");

        CombatAssistClientKeybinds.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                aimbotController.reset();
                autoMaceController.reset();
                return;
            }

            aimbotController.tick(client, aimbotEnabled, 3.0, 0.4F);
            autoMaceController.tick(client, autoMaceEnabled, 4.0, true);
        });
    }
}
