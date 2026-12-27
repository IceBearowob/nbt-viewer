package ice.nbtviewer.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import ice.nbtviewer.NbtViewer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** JSON configuration stored in config/nbt-viewer.json. */
public final class NbtViewerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "nbt-viewer.json";

    private static volatile NbtViewerConfig instance = new NbtViewerConfig();

    public boolean enabled = true;
    public boolean showItemTooltip = true;

    public static NbtViewerConfig get() {
        return instance;
    }

    public static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public static boolean enabled() {
        return instance.enabled;
    }

    public static boolean showItemTooltip() {
        return instance.showItemTooltip;
    }

    public NbtViewerConfig copy() {
        NbtViewerConfig copy = new NbtViewerConfig();
        copy.enabled = enabled;
        copy.showItemTooltip = showItemTooltip;
        return copy;
    }

    public static NbtViewerConfig fromJson(String json) {
        NbtViewerConfig parsed = GSON.fromJson(json, NbtViewerConfig.class);
        return parsed != null ? parsed : new NbtViewerConfig();
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static void load() {
        Path path = getConfigPath();
        boolean parsedOk = true;
        NbtViewerConfig loaded = new NbtViewerConfig();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                NbtViewerConfig parsed = GSON.fromJson(reader, NbtViewerConfig.class);
                if (parsed != null) {
                    loaded = parsed;
                }
            } catch (IOException | JsonParseException e) {
                parsedOk = false;
                NbtViewer.LOGGER.warn("[NBT-Viewer] Failed to read config {}, using defaults.", path, e);
            }
        }
        instance = loaded;
        if (parsedOk) {
            save();
        }
    }

    public static void applyAndSave(NbtViewerConfig next) {
        instance = next != null ? next.copy() : new NbtViewerConfig();
        save();
    }

    public static void save() {
        Path path = getConfigPath();
        NbtViewerConfig current = instance;
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(current, writer);
            }
        } catch (IOException e) {
            NbtViewer.LOGGER.warn("[NBT-Viewer] Failed to save config {}", path, e);
        }
    }
}
