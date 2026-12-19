package com.aetherium.visuals.client.hud;

import com.aetherium.visuals.client.menu.AetheriumHubScreen;
import com.aetherium.visuals.client.menu.AetheriumPortraits;
import com.aetherium.visuals.client.menu.AetheriumSectionScreen;
import com.aetherium.visuals.client.menu.AetheriumTheme;
import com.aetherium.visuals.client.menu.CharacterMenuState;
import com.aetherium.visuals.client.profile.ProfileNetworking;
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
    static final String[] FIELDS = {"Vida", "Armadura", "Nivel MC", "Raza", "Clase", "Rango", "Clan", "Dinero", "Título", "Pacto"};
    static boolean visible = true;
    static boolean notifications = true;
    static final boolean[] shown = {true, true, true, true, true, true, true, true, true, true};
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

    private record Row(int kind, String text, int color, String id, boolean race) {}

    private static String rankId() {
        String id = ProfileNetworking.rank.toLowerCase(java.util.Locale.ROOT).replace("rango", "").trim()
                .replace("+", "plus").replace("í", "i").replace(" ", "");
        return id.matches("[a-z0-9_]+") ? id : "";
    }

    static void drawPlain(DrawContext c) {
        MinecraftClient client = MinecraftClient.getInstance();
        var player = client.player;
        var font = client.textRenderer;
        java.util.List<Row> rows = new java.util.ArrayList<>();
        // kind: 0 text, 1 health bar, 2 icon + text, 3 rank emblem + text, 4 favour bar
        if (shown[0]) rows.add(new Row(1, "", 0, "", false));
        String stats = (shown[1] ? "Armadura " + player.getArmor() + "  " : "") + (shown[2] ? "Nivel " + player.experienceLevel : "");
        if (!stats.isEmpty()) rows.add(new Row(0, stats, 0xFFE8E1D0, "", false));
        if (shown[3] && chosen(CharacterMenuState.raceName)) rows.add(new Row(2, CharacterMenuState.raceName, 0xFFFFFFFF, CharacterMenuState.raceId, true));
        if (shown[4] && chosen(CharacterMenuState.className)) rows.add(new Row(2, CharacterMenuState.className, 0xFFFFFFFF, CharacterMenuState.classId, false));
        if (shown[5] && !ProfileNetworking.rank.isBlank()) rows.add(new Row(3, ProfileNetworking.rank, 0xFFFFFFFF, rankId(), false));
        if (shown[6] && !ProfileNetworking.clan.isBlank()) rows.add(new Row(0, "Clan: " + ProfileNetworking.clan, 0xFFC9A8FF, "", false));
        if (shown[7] && ProfileNetworking.received) {
            rows.add(new Row(0, "Dinero: " + String.format(java.util.Locale.ROOT, "%,.0f", ProfileNetworking.money), 0xFFFFD45A, "", false));
        }
        if (shown[9] && !ProfileNetworking.pactType.isEmpty() && !ProfileNetworking.pactName.isBlank()) {
            rows.add(new Row(0, ProfileNetworking.pactLabel() + " " + ProfileNetworking.pactName, ProfileNetworking.pactColor(), "", false));
            if (ProfileNetworking.favor >= 0) rows.add(new Row(4, "Favor " + ProfileNetworking.favor + "%", ProfileNetworking.pactColor(), "", false));
        }
        String name = player.getName().getString();
        String title = shown[8] ? ProfileNetworking.equipped : "";
        int w = Math.max(116, font.getWidth(name) + 14);
        w = Math.max(w, font.getWidth(title) + 14);
        int height = 8 + 11 + (title.isBlank() ? 0 : 11);
        for (Row r : rows) {
            w = Math.max(w, font.getWidth(r.text()) + (r.kind() >= 2 && r.kind() != 4 ? 32 : 14));
            height += r.kind() == 1 ? 13 : r.kind() >= 2 && r.kind() != 4 ? 15 : r.kind() == 4 ? 13 : 12;
        }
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
        int row = 16;
        if (!title.isBlank()) {
            c.drawTextWithShadow(font, title, 7, row, 0xFFE8C77A);
            row += 11;
        }
        for (Row r : rows) {
            switch (r.kind()) {
                case 1 -> {
                    float ratio = Math.max(0, Math.min(1, player.getHealth() / player.getMaxHealth()));
                    c.fill(6, row, w - 6, row + 10, 0xC0300A12);
                    c.fillGradient(6, row, 6 + Math.round((w - 12) * ratio), row + 10, 0xFFE8495A, 0xFF9C1C30);
                    c.drawCenteredTextWithShadow(font, Math.round(player.getHealth()) + " / " + Math.round(player.getMaxHealth()), w / 2, row + 1, 0xFFFFFFFF);
                    row += 13;
                }
                case 2 -> {
                    AetheriumPortraits.draw(c, "icons", r.race(), r.id(), 6, row, 13);
                    c.drawTextWithShadow(font, r.text(), 23, row + 3, r.color());
                    row += 15;
                }
                case 3 -> {
                    var tex = net.minecraft.util.Identifier.of("aetherium", "textures/gui/ranks/" + r.id() + ".png");
                    if (!r.id().isEmpty() && client.getResourceManager().getResource(tex).isPresent()) {
                        c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, tex, 6, row, 0, 0, 13, 13, 13, 13);
                    }
                    c.drawTextWithShadow(font, "Aventurero " + r.text(), 23, row + 3, r.color());
                    row += 15;
                }
                case 4 -> {
                    int pct = ProfileNetworking.favor;
                    c.fill(6, row, w - 6, row + 9, 0xC0141026);
                    c.fillGradient(6, row, 6 + Math.round((w - 12) * pct / 100f), row + 9, 0xFFFFFFFF & r.color(), r.color());
                    c.drawBorder(6, row, w - 12, 9, 0x80FFFFFF);
                    c.drawCenteredTextWithShadow(font, r.text(), w / 2, row + 1, 0xFFFFFFFF);
                    row += 13;
                }
                default -> {
                    c.drawTextWithShadow(font, r.text(), 7, row + 1, r.color());
                    row += 12;
                }
            }
        }
        c.getMatrices().pop();
    }

    // Frame geometry measured on textures/gui/hud_frame.png (900 x 360).
    private static final int FRAME_W = 900, FRAME_H = 360;
    private static final int[] WINDOW = {102, 68, 276, 267};
    private static final int[][] ROWS = {{62, 97}, {106, 134}, {142, 165}, {175, 199}, {208, 232}, {242, 268}, {277, 304}};
    private static final int TEXT_X = 325, TEXT_W = 395, LABEL = 0xFFC9C2D8;

    /** Player panel inside the ornate frame; falls back to the plain panel without the texture. */
    static void draw(DrawContext c) {
        MinecraftClient client = MinecraftClient.getInstance();
        var frame = net.minecraft.util.Identifier.of("aetherium", "textures/gui/hud_frame.png");
        if (client.getResourceManager().getResource(frame).isEmpty()) {
            drawPlain(c);
            return;
        }
        float f = 300F * scale / 100F / FRAME_W;
        int px = Math.max(0, Math.min(x, c.getScaledWindowWidth() - Math.round(FRAME_W * f)));
        int py = Math.max(0, Math.min(y, c.getScaledWindowHeight() - Math.round(FRAME_H * f)));
        c.getMatrices().push();
        c.getMatrices().translate(px, py, 0);
        c.getMatrices().scale(f, f, 1);
        // Portrait first: the frame has a transparent window.
        int size = Math.min(WINDOW[2] - WINDOW[0], WINDOW[3] - WINDOW[1]);
        int wx = WINDOW[0] + (WINDOW[2] - WINDOW[0] - size) / 2, wy = WINDOW[1] + (WINDOW[3] - WINDOW[1] - size) / 2;
        String raceId = CharacterMenuState.raceId == null ? "" : CharacterMenuState.raceId;
        if (!AetheriumPortraits.draw(c, "portraits", true, raceId, wx, wy, size)) {
            net.minecraft.client.gui.PlayerSkinDrawer.draw(c, client.player.getSkinTextures(), wx, wy, size);
        }
        c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, frame, 0, 0, 0, 0, FRAME_W, FRAME_H, FRAME_W, FRAME_H);
        int accent = AetheriumTheme.current().accent;
        row(c, 0, new String[][]{{"Jugador: ", String.valueOf(LABEL)}, {client.player.getName().getString(), String.valueOf(accent)}});
        boolean race = shown[3] && chosen(CharacterMenuState.raceName), job = shown[4] && chosen(CharacterMenuState.className);
        if (race || job) {
            java.util.List<String[]> parts = new java.util.ArrayList<>();
            if (race) {
                parts.add(new String[]{"Raza: ", String.valueOf(LABEL)});
                parts.add(new String[]{CharacterMenuState.raceName, String.valueOf(0xFFFFFFFF)});
            }
            if (race && job) parts.add(new String[]{"  |  ", String.valueOf(LABEL)});
            if (job) {
                parts.add(new String[]{"Clase: ", String.valueOf(LABEL)});
                parts.add(new String[]{CharacterMenuState.className, String.valueOf(0xFF7FD8FF)});
            }
            row(c, 1, parts.toArray(new String[0][]));
        }
        if (shown[5] && !ProfileNetworking.rank.isBlank()) {
            row(c, 2, new String[][]{{"Rango de Aventurero: ", String.valueOf(LABEL)}, {ProfileNetworking.rank, String.valueOf(0xFFFFC857)}});
        }
        if (shown[6] && !ProfileNetworking.clan.isBlank()) {
            row(c, 3, new String[][]{{"Clan: ", String.valueOf(LABEL)}, {ProfileNetworking.clan, String.valueOf(0xFFE08CFF)}});
        }
        if (shown[7] && ProfileNetworking.received) {
            row(c, 4, new String[][]{{"Dinero: ", String.valueOf(LABEL)},
                    {String.format(java.util.Locale.ROOT, "%,.0f", ProfileNetworking.money), String.valueOf(0xFF8CFF9C)}});
        }
        if (shown[8] && !ProfileNetworking.equipped.isBlank()) {
            row(c, 5, new String[][]{{"Título Equipado: ", String.valueOf(LABEL)}, {ProfileNetworking.equipped, String.valueOf(0xFFFFC857)}});
        }
        if (shown[9] && !ProfileNetworking.pactType.isEmpty() && !ProfileNetworking.pactName.isBlank()) {
            java.util.List<String[]> parts = new java.util.ArrayList<>();
            parts.add(new String[]{"Pacto: ", String.valueOf(LABEL)});
            parts.add(new String[]{ProfileNetworking.pactName, String.valueOf(ProfileNetworking.pactColor())});
            if (ProfileNetworking.favor >= 0) {
                parts.add(new String[]{"  |  Favorabilidad: ", String.valueOf(LABEL)});
                parts.add(new String[]{ProfileNetworking.favor + "%", String.valueOf(0xFF7FD8FF)});
            }
            row(c, 6, parts.toArray(new String[0][]));
        }
        c.getMatrices().pop();
    }

    /** One line of coloured pieces, centred in the frame row and shrunk to fit. */
    private static void row(DrawContext c, int index, String[][] parts) {
        var font = MinecraftClient.getInstance().textRenderer;
        int width = 0;
        for (String[] p : parts) width += font.getWidth(p[0]);
        float k = Math.min(2.3F, TEXT_W / (float) Math.max(1, width));
        float cy = (ROWS[index][0] + ROWS[index][1]) / 2F;
        c.getMatrices().push();
        c.getMatrices().translate(TEXT_X, cy - 4.5F * k, 0);
        c.getMatrices().scale(k, k, 1);
        int cursor = 0;
        for (String[] p : parts) {
            c.drawTextWithShadow(font, p[0], cursor, 0, Integer.parseInt(p[1]));
            cursor += font.getWidth(p[0]);
        }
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
