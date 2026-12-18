package dev.visualclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visualclient.json");

    public static final String[] THEMES = {"Aqua", "Purple", "Red", "Green", "Rainbow"};
    private static final int[] COLORS = {0xFF35D0FF, 0xFFB06CFF, 0xFFFF5566, 0xFF55E080};
    public static final int[] ZOOMS = {2, 3, 4, 6, 8};

    public static int theme = 0;
    public static int zoom = 4;

    public static final String[] KILLER_MODES = {"Players", "Animals", "Both"};
    public static final double KILLER_RANGE = 6.0;
    public static int killerMode = 0;

    private static final class Data {
        int theme;
        int zoom = 4;
        int killerMode;
        Map<String, Entry> modules = new HashMap<>();
    }

    private static final class Entry {
        boolean enabled;
        int x, y;
    }

    public static int accent() {
        if (theme < COLORS.length) return COLORS[theme];
        float hue = (System.currentTimeMillis() % 4000L) / 4000f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.6f, 1f);
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data == null) return;
            theme = Math.floorMod(data.theme, THEMES.length);
            zoom = Math.max(2, Math.min(8, data.zoom));
            killerMode = Math.floorMod(data.killerMode, KILLER_MODES.length);
            for (Module m : Module.values()) {
                Entry e = data.modules.get(m.name());
                if (e == null) continue;
                m.enabled = e.enabled;
                m.x = e.x;
                m.y = e.y;
            }
        } catch (IOException | RuntimeException e) {
            VisualClient.LOGGER.warn("Не удалось прочитать конфиг", e);
        }
    }

    public static void save() {
        Data data = new Data();
        data.theme = theme;
        data.zoom = zoom;
        data.killerMode = killerMode;
        for (Module m : Module.values()) {
            Entry e = new Entry();
            e.enabled = m.enabled;
            e.x = m.x;
            e.y = m.y;
            data.modules.put(m.name(), e);
        }
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            VisualClient.LOGGER.warn("Не удалось сохранить конфиг", e);
        }
    }
}
