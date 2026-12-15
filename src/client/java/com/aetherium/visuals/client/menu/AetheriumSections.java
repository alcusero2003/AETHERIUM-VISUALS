package com.aetherium.visuals.client.menu;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

/**
 * Extra buttons of the main menu. New plugins: add them in config/aetherium_menu.json.
 * Other client mods: call register().
 */
public final class AetheriumSections {
    public record Section(String name, String description, String icon, Runnable action) {}

    private static final List<Section> REGISTERED = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aetherium_menu.json");

    private AetheriumSections() {}

    public static void register(String name, String description, String icon, Runnable action) {
        REGISTERED.add(new Section(name, description, icon, action));
    }

    /** Registered sections plus the file ones; the file is read every time the menu opens. */
    static List<Section> extra() {
        List<Section> out = new ArrayList<>(REGISTERED);
        try {
            if (!Files.exists(FILE)) Files.writeString(FILE, "[]\n");
            for (JsonElement element : JsonParser.parseString(Files.readString(FILE)).getAsJsonArray()) {
                JsonObject o = element.getAsJsonObject();
                String command = o.get("command").getAsString().replaceFirst("^/", "");
                out.add(new Section(o.get("name").getAsString(),
                        o.has("description") ? o.get("description").getAsString() : "/" + command,
                        o.has("icon") ? o.get("icon").getAsString() : "mundo",
                        () -> {
                            MinecraftClient client = MinecraftClient.getInstance();
                            client.setScreen(null);
                            // The server decides whether the player may run it.
                            if (client.player != null) client.player.networkHandler.sendChatCommand(command);
                        }));
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger("aetherium_visuals")
                    .warn("aetherium_menu.json no se pudo leer: {}", e.getMessage());
        }
        return out;
    }
}
