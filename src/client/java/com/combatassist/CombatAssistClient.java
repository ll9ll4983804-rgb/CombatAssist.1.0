package com.combatassist;

import com.combatassist.combat.AimbotController;
import com.combatassist.combat.AutoMaceController;
import com.combatassist.command.CombatAssistCommand;
import com.combatassist.config.CombatAssistConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class CombatAssistClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CombatAssistConfig.load();
        new CombatAssistClientKeybinds().onInitializeClient();
        CombatAssistCommand.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AimbotController.tick(client);
            AutoMaceController.tick(client);
        });
    }
}
