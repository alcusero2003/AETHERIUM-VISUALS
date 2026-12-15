package com.aetherium.visuals.client.hud;

import com.aetherium.visuals.client.menu.AetheriumHubScreen;
import com.aetherium.visuals.client.menu.AetheriumPortraits;
import com.aetherium.visuals.client.menu.AetheriumSectionScreen;
import com.aetherium.visuals.client.menu.AetheriumTheme;
import com.aetherium.visuals.client.menu.CharacterMenuState;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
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

    private static boolean chosen(String v) {
        return v != null && !v.isBlank() && !v.equals("—") && !v.startsWith("Sin ");
    }

    static void draw(DrawContext c) {
        MinecraftClient client = MinecraftClient.getInstance();
        var player = client.player;
        var font = client.textRenderer;
        boolean race = shown[3] && chosen(CharacterMenuState.raceName);
        boolean job = shown[4] && chosen(CharacterMenuState.className);
        String stats = (shown[1] ? "Armadura " + player.getArmor() + "  " : "")
                + (shown[2] ? "Nivel " + player.experienceLevel : "");
        String name = player.getName().getString();
        int w = Math.max(112, Math.max(font.getWidth(name), font.getWidth(stats)) + 14);
        if (race) w = Math.max(w, font.getWidth(CharacterMenuState.raceName) + 30);
        if (job) w = Math.max(w, font.getWidth(CharacterMenuState.className) + 30);
        int height = 18 + (shown[0] ? 13 : 0) + (stats.isEmpty() ? 0 : 12) + (race ? 14 : 0) + (job ? 14 : 0);
        float s = scale / 100F;
        int px = Math.max(0, Math.min(x, c.getScaledWindowWidth() - Math.round(w * s)));
        int py = Math.max(0, Math.min(y, c.getScaledWindowHeight() - Math.round(height * s)));
        int accent = AetheriumTheme.current().accent;
        int alpha = (opacity * 255 / 100) << 24;
        c.getMatrices().push();
        c.getMatrices().translate(px, py, 0);
        c.getMatrices().scale(s, s, 1);
        c.fillGradient(0, 0, w, height, alpha | 0x1E1838, alpha | 0x080712);
        c.drawBorder(0, 0, w, height, accent);
        for (int cx : new int[]{0, w - 3}) {
            c.fill(cx, 0, cx + 3, 3, 0xFFE8C77A);
            c.fill(cx, height - 3, cx + 3, height, 0xFFE8C77A);
        }
        c.drawTextWithShadow(font, name, 7, 5, accent);
        int row = 17;
        if (shown[0]) {
            float ratio = Math.max(0, Math.min(1, player.getHealth() / player.getMaxHealth()));
            c.fill(6, row, w - 6, row + 10, 0xC0300A12);
            c.fillGradient(6, row, 6 + Math.round((w - 12) * ratio), row + 10, 0xFFE8495A, 0xFF9C1C30);
            c.drawCenteredTextWithShadow(font, Math.round(player.getHealth()) + " / "
                    + Math.round(player.getMaxHealth()), w / 2, row + 1, 0xFFFFFFFF);
            row += 13;
        }
        if (!stats.isEmpty()) {
            c.drawTextWithShadow(font, stats, 7, row + 1, 0xFFE8E1D0);
            row += 12;
        }
        if (race) row = emblemLine(c, true, CharacterMenuState.raceId, CharacterMenuState.raceName, row);
        if (job) emblemLine(c, false, CharacterMenuState.classId, CharacterMenuState.className, row);
        c.getMatrices().pop();
    }

    private static int emblemLine(DrawContext c, boolean race, String id, String text, int row) {
        AetheriumPortraits.draw(c, "icons", race, id, 6, row, 13);
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 23, row + 3, 0xFFFFFFFF);
        return row + 14;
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
