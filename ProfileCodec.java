package com.theking.client.config;

import com.google.gson.*;
import com.theking.client.module.Mod;
import com.theking.client.module.ModuleManager;
import com.theking.client.setting.Setting;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Perfiles exportables: JSON -> gzip -> base64url, con prefijo "THEKING1:".
 * El formato JSON es {name, author, mc, modules:{id:{enabled, settings:{nombre:valor}}}}.
 * Los ajustes desconocidos se ignoran, asi que tambien puede leer perfiles con prefijo "SAFETY1:"
 * (solo los ajustes que tengan el mismo nombre).
 */
public final class ProfileCodec {
    public static final String PREFIX = "THEKING1:";
    private static final Gson GSON = new GsonBuilder().create();

    private ProfileCodec() {}

    public static JsonObject toJson(String name, String author) {
        JsonObject root = new JsonObject();
        root.addProperty("name", name);
        root.addProperty("author", author);
        root.addProperty("mc", "1.21.4");
        JsonObject mods = new JsonObject();
        for (Mod m : ModuleManager.all()) {
            JsonObject mo = new JsonObject();
            mo.addProperty("enabled", m.isEnabled());
            JsonObject st = new JsonObject();
            for (Setting<?> s : m.settings) st.add(s.name, s.toJson());
            mo.add("settings", st);
            mods.add(m.id, mo);
        }
        root.add("modules", mods);
        return root;
    }

    /** @return cantidad de valores aplicados */
    public static int applyJson(JsonObject root) {
        int applied = 0;
        if (!root.has("modules") || !root.get("modules").isJsonObject()) return 0;
        for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("modules").entrySet()) {
            Mod m = ModuleManager.byId(e.getKey());
            if (m == null || !e.getValue().isJsonObject()) continue;
            JsonObject mo = e.getValue().getAsJsonObject();
            try {
                if (mo.has("enabled")) { m.setEnabled(mo.get("enabled").getAsBoolean()); applied++; }
            } catch (RuntimeException ignored) {}
            if (mo.has("settings") && mo.get("settings").isJsonObject()) {
                for (Map.Entry<String, JsonElement> se : mo.getAsJsonObject("settings").entrySet()) {
                    Setting<?> s = m.find(se.getKey());
                    if (s == null) continue;
                    try {
                        s.fromJson(se.getValue());
                        applied++;
                    } catch (RuntimeException ignored) {}
                }
            }
        }
        return applied;
    }

    public static String encode(String name, String author) {
        byte[] raw = GSON.toJson(toJson(name, author)).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(raw);
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bos.toByteArray());
    }

    /** @return cantidad de valores aplicados. Lanza excepcion si el codigo no es valido. */
    public static int decode(String code) {
        String c = code.trim();
        int colon = c.indexOf(':');
        if (colon < 0 || colon > 12) throw new IllegalArgumentException("Falta el prefijo");
        byte[] zipped = Base64.getUrlDecoder().decode(c.substring(colon + 1));
        try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(zipped))) {
            byte[] raw = gz.readNBytes(1 << 20); // maximo 1 MB
            JsonElement root = JsonParser.parseString(new String(raw, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) throw new IllegalArgumentException("JSON invalido");
            return applyJson(root.getAsJsonObject());
        } catch (IOException ex) {
            throw new IllegalArgumentException("Codigo corrupto", ex);
        }
    }
}
