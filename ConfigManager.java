package com.theking.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("theking_client.json");
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(ProfileCodec.toJson("auto", "")), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[TheKing] No se pudo guardar la config: " + e);
        }
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) { save(); return; }
        try {
            String s = Files.readString(f, StandardCharsets.UTF_8);
            ProfileCodec.applyJson(JsonParser.parseString(s).getAsJsonObject());
        } catch (Exception e) {
            System.err.println("[TheKing] Config invalida, se usan valores por defecto: " + e);
        }
    }
}
