package com.combatassist.command;

import com.combatassist.config.CombatAssistConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

public class CombatAssistCommand {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommands.literal("combatassist")
                .then(ClientCommands.literal("reload")
                        .executes(ctx -> {
                            CombatAssistConfig.load();
                            ctx.getSource().sendFeedback(Component.literal("Config reloaded"));
                            return 1;
                        }))
                .then(ClientCommands.literal("aimbot")
                        .executes(ctx -> {
                            CombatAssistConfig cfg = CombatAssistConfig.get();
                            cfg.toggleAimbot();
                            ctx.getSource().sendFeedback(
                                    Component.literal("Aimbot: " + (cfg.aimbotEnabled ? "ON" : "OFF"))
                            );
                            return 1;
                        }))
                .then(ClientCommands.literal("mace")
                        .executes(ctx -> {
                            CombatAssistConfig cfg = CombatAssistConfig.get();
                            cfg.toggleAutoMace();
                            ctx.getSource().sendFeedback(
                                    Component.literal("AutoMace: " + (cfg.autoMaceEnabled ? "ON" : "OFF"))
                            );
                            return 1;
                        }))
                .then(ClientCommands.literal("range")
                        .then(ClientCommands.argument("value", DoubleArgumentType.doubleArg(1.0, 8.0))
                                .executes(ctx -> {
                                    double value = DoubleArgumentType.getDouble(ctx, "value");
                                    CombatAssistConfig cfg = CombatAssistConfig.get();
                                    cfg.targetRange = value;
                                    cfg.clampAndSave();
                                    ctx.getSource().sendFeedback(
                                            Component.literal("Target range set to: " + cfg.targetRange)
                                    );
                                    return 1;
                                })))
                .then(ClientCommands.literal("status")
                        .executes(ctx -> {
                            CombatAssistConfig cfg = CombatAssistConfig.get();
                            ctx.getSource().sendFeedback(Component.literal(
                                    "Aimbot=" + cfg.aimbotEnabled
                                            + ", AutoMace=" + cfg.autoMaceEnabled
                                            + ", Range=" + cfg.targetRange
                            ));
                            return 1;
                        })));
    }
}
