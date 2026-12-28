package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BlackLanternConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static BlackLanternConfig instance = new BlackLanternConfig();

    public int chargePerPlayer = 200;
    public int chargePerMob = 100;
    public int soulsPerKill = 10;
    public int heartRipHealthPercent = 30;
    public int heartRipBonusPercent = 10;

    public static BlackLanternConfig get() {
        return instance;
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("blacklantern.json");
        try {
            if (Files.exists(file)) {
                BlackLanternConfig loaded = GSON.fromJson(Files.readString(file), BlackLanternConfig.class);
                if (loaded != null) instance = loaded;
            }
            Files.writeString(file, GSON.toJson(instance));
        } catch (IOException | JsonParseException exception) {
            BlackestNightV2.LOGGER.error("Could not load {}, using defaults", file, exception);
        }
    }
}
