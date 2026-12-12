package com.combatassist.command;

import com.combatassist.config.CombatAssistConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class CombatAssistCommand {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<ClientCommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("combatassist")
                .then(Commands.literal("reload")
                        .executes(ctx -> {
                            CombatAssistConfig.load();
                            ctx.getSource().sendFeedback(Component.literal("Config reloaded"));
                            return 1;
                        }))
                .then(Commands.literal("aimbot")
                        .executes(ctx -> {
                            CombatAssistConfig cfg = CombatAssistConfig.get();
                            cfg.toggleAimbot();
                            ctx.getSource().sendFeedback(
                                    Component.literal("Aimbot: " + (cfg.aimbotEnabled ? "ON" : "OFF"))
                            );
                            return 1;
                        }))
                .then(Commands.literal("mace")
                        .executes(ctx -> {
                            CombatAssistConfig cfg = CombatAssistConfig.get();
                            cfg.toggleAutoMace();
                            ctx.getSource().sendFeedback(
                                    Component.literal("AutoMace: " + (cfg.autoMaceEnabled ? "ON" : "OFF"))
                            );
                            return 1;
                        }))
                .then(Commands.literal("range")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(1.0, 8.0))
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
                .then(Commands.literal("status")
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
