package dev.visualcraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VisualCraftConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visualcraft.json");
    private static VisualCraftConfig instance = new VisualCraftConfig();

    public boolean chatAnimations = true;
    public boolean interfaceAnimations = true;
    public boolean inventoryAnimations = true;
    public boolean buttonAnimations = true;
    public boolean previewEnabled = true;
    public double animationScale = 1.0;
    public String profile = "Smooth";

    public static VisualCraftConfig get() { return instance; }

    public static void load() {
        if (Files.exists(FILE)) {
            try {
                VisualCraftConfig loaded = GSON.fromJson(Files.readString(FILE), VisualCraftConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception exception) {
                VisualCraft.LOGGER.warn("Could not load VisualCraft config; using defaults", exception);
            }
        }
        instance.sanitize();
    }

    public void save() {
        sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException exception) {
            VisualCraft.LOGGER.error("Could not save VisualCraft config", exception);
        }
    }

    private void sanitize() {
        animationScale = Animation.clamp(animationScale, 0.25, 2.0);
        if (profile == null) profile = "Smooth";
    }
}
