package com.combatassist.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class CombatAssistConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "combat-assist.json";

    private static CombatAssistConfig instance;

    public boolean aimbotEnabled = true;
    public boolean autoMaceEnabled = true;

    public double targetRange = 3.0;
    public float aimSpeedDegPerTick = 18.0f;
    public boolean requireLineOfSight = true;

    public double minFallDistanceForMace = 1.5;
    public boolean autoSwitchToMace = true;

    public static CombatAssistConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static CombatAssistConfig load() {
        Path path = getConfigPath();
        CombatAssistConfig cfg = new CombatAssistConfig();

        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                CombatAssistConfig parsed = GSON.fromJson(json, CombatAssistConfig.class);
                if (parsed != null) {
                    cfg = parsed;
                }
            } catch (IOException | RuntimeException e) {
                // Keep defaults when config file cannot be parsed
            }
        }

        cfg.clampAndSave();
        return cfg;
    }

    public void save() {
        Path path = getConfigPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public void clampAndSave() {
        if (targetRange < 1.0) targetRange = 1.0;
        if (targetRange > 8.0) targetRange = 8.0;
        if (aimSpeedDegPerTick < 1.0f) aimSpeedDegPerTick = 1.0f;
        if (aimSpeedDegPerTick > 180.0f) aimSpeedDegPerTick = 180.0f;
        if (minFallDistanceForMace < 0.0) minFallDistanceForMace = 0.0;
        save();
    }

    public void toggleAimbot() {
        aimbotEnabled = !aimbotEnabled;
        save();
    }

    public void toggleAutoMace() {
        autoMaceEnabled = !autoMaceEnabled;
        save();
    }

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }
}
