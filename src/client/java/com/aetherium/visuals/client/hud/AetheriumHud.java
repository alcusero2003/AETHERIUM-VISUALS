package com.aetherium.visuals.client.hud;

import com.aetherium.visuals.client.menu.AetheriumHubScreen;
import com.aetherium.visuals.client.menu.AetheriumSectionScreen;
import com.aetherium.visuals.client.menu.AetheriumTheme;
import com.aetherium.visuals.client.menu.CharacterMenuState;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Movable status panel. It only shows values the client actually has. */
public final class AetheriumHud {
    static final String[] FIELDS = {"Vida", "Armadura", "Nivel MC", "Raza", "Clase"};
    static boolean visible = true;
    static boolean notifications = true;
    static final boolean[] shown = {true, true, true, true, true};
    static int x = 6, y = 6, scale = 100, opacity = 70;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aetherium_hud.properties");

    private AetheriumHud() {}

    public static void register() {
        load();
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (visible && client.player != null && !client.options.hudHidden
                    && !(client.currentScreen instanceof HudEditorScreen)) {
                draw(context);
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AetheriumHubScreen
                    || screen instanceof AetheriumSectionScreen && screen.getTitle().getString().equals("Ajustes")) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("HUD"),
                                b -> client.setScreen(new HudEditorScreen(screen)))
                        .dimensions(screen.width - 148, 8, 68, 18).build());
            }
        });
    }

    private static List<String> lines(MinecraftClient client) {
        var player = client.player;
        String[] values = {
                Math.round(player.getHealth()) + " / " + Math.round(player.getMaxHealth()),
                String.valueOf(player.getArmor()),
                String.valueOf(player.experienceLevel),
                CharacterMenuState.raceName,
                CharacterMenuState.className};
        List<String> out = new ArrayList<>();
        for (int i = 0; i < FIELDS.length; i++) {
            String v = values[i];
            boolean empty = v == null || v.isBlank() || v.equals("—") || v.startsWith("Sin ");
            if (shown[i] && !empty) out.add(FIELDS[i] + ": " + v);
        }
        return out;
    }

    static void draw(DrawContext c) {
        MinecraftClient client = MinecraftClient.getInstance();
        List<String> lines = lines(client);
        if (lines.isEmpty()) return;
        int w = 0;
        for (String line : lines) w = Math.max(w, client.textRenderer.getWidth(line));
        float s = scale / 100F;
        int height = lines.size() * 11 + 7;
        // Keep the panel on screen after a resolution change.
        int px = Math.max(0, Math.min(x, c.getScaledWindowWidth() - Math.round((w + 12) * s)));
        int py = Math.max(0, Math.min(y, c.getScaledWindowHeight() - Math.round(height * s)));
        int accent = AetheriumTheme.current().accent;
        c.getMatrices().push();
        c.getMatrices().translate(px, py, 0);
        c.getMatrices().scale(s, s, 1);
        c.fill(0, 0, w + 12, height, (opacity * 255 / 100) << 24 | 0x0E0C1E);
        c.fill(0, 0, 2, height, accent);
        for (int i = 0; i < lines.size(); i++) {
            c.drawTextWithShadow(client.textRenderer, lines.get(i), 7, 5 + i * 11, 0xFFFFFFFF);
        }
        c.getMatrices().pop();
    }

    private static void load() {
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            p.load(reader);
            visible = Boolean.parseBoolean(p.getProperty("visible", "true"));
            notifications = Boolean.parseBoolean(p.getProperty("notifications", "true"));
            x = Integer.parseInt(p.getProperty("x", "6"));
            y = Integer.parseInt(p.getProperty("y", "6"));
            scale = Integer.parseInt(p.getProperty("scale", "100"));
            opacity = Integer.parseInt(p.getProperty("opacity", "70"));
            for (int i = 0; i < shown.length; i++) {
                shown[i] = Boolean.parseBoolean(p.getProperty("field" + i, "true"));
            }
        } catch (Exception ignored) {
            // First run or damaged file: keep the defaults.
        }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("visible", String.valueOf(visible));
        p.setProperty("notifications", String.valueOf(notifications));
        p.setProperty("x", String.valueOf(x));
        p.setProperty("y", String.valueOf(y));
        p.setProperty("scale", String.valueOf(scale));
        p.setProperty("opacity", String.valueOf(opacity));
        for (int i = 0; i < shown.length; i++) p.setProperty("field" + i, String.valueOf(shown[i]));
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            p.store(writer, "AETHERIUM HUD");
        } catch (Exception ignored) {
            // The settings still apply until the game closes.
        }
    }
}
