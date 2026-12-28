package de.coldessential;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean enabled = true;
    public java.util.Set<String> lockedItems = new java.util.HashSet<>();
    public int theme = 0;
    public String creatorCode = "";
    public static Config data = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("coldessential.json");

    public static void load() {
        try {
            if (Files.exists(FILE)) data = new Gson().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) {
            System.err.println("Cold Essential: Config nicht lesbar: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(data));
        } catch (Exception e) {
            System.err.println("Cold Essential: Speichern fehlgeschlagen: " + e);
        }
    }

    public static String id(net.minecraft.item.ItemStack stack) {
        return net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString();
    }

    public static boolean isLocked(net.minecraft.item.ItemStack stack) {
        return data.enabled && !stack.isEmpty() && data.lockedItems.contains(id(stack));
    }
}
