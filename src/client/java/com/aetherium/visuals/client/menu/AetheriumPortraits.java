package com.aetherium.visuals.client.menu;

import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

/** Portraits and emblems by catalog id, plus button ornaments. */
public final class AetheriumPortraits {
    private AetheriumPortraits() {}

    /** Draws textures/gui/{what}/{kind}/{id}.png; returns false when there is none. */
    static boolean draw(DrawContext c, String what, boolean race, String id, int x, int y, int size) {
        if (!id.matches("[a-z0-9_]+")) return false;
        Identifier texture = Identifier.of("aetherium",
                "textures/gui/" + what + "/" + (race ? "races/" : "classes/") + id + ".png");
        if (MinecraftClient.getInstance().getResourceManager().getResource(texture).isEmpty()) return false;
        c.drawTexture(RenderLayer::getGuiTextured, texture, x, y, 0, 0, size, size, size, size);
        return true;
    }

    static void decor(DrawContext c, String name, int x, int y, int w, int h) {
        Identifier texture = Identifier.of("aetherium", "textures/gui/decor/" + name + ".png");
        if (MinecraftClient.getInstance().getResourceManager().getResource(texture).isEmpty()) return;
        c.drawTexture(RenderLayer::getGuiTextured, texture, x, y, 0, 0, w, h, w, h);
    }

    /** Section emblem over the hub card, plus separator and banners around the title. */
    private static void hub(DrawContext c, ClickableWidget button) {
        int size = Math.min(button.getHeight() - 16, 30);
        if (size < 14) return;
        String name = button.getMessage().getString().toLowerCase(java.util.Locale.ROOT);
        decor(c, "menu_" + name, button.getX() + (button.getWidth() - size) / 2, button.getY() + 3, size, size);
    }

    /** Gold corners and a violet gem over existing buttons; positions and sizes stay. */
    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            boolean ours = screen instanceof AetheriumHubScreen || screen instanceof AetheriumCatalogScreen
                    || screen instanceof AetheriumSectionScreen || screen instanceof AetheriumCharacterScreen;
            if (!ours) return;
            ScreenEvents.afterRender(screen).register((current, c, mouseX, mouseY, delta) -> {
                List<ClickableWidget> widgets = Screens.getButtons(current);
                for (ClickableWidget button : widgets) {
                    if (button.visible && button.getHeight() >= 18 && button.getWidth() < current.width / 2) {
                        ornament(c, button.getX(), button.getY(), button.getWidth(), button.getHeight());
                        if (current instanceof AetheriumHubScreen) hub(c, button);
                    }
                }
                if (current instanceof AetheriumHubScreen) {
                    decor(c, "separador", current.width / 2 - 80, 24, 160, 16);
                    if (current.width >= 520) {
                        decor(c, "estandarte_izq", current.width / 2 - 108, 5, 20, 30);
                        decor(c, "estandarte_der", current.width / 2 + 88, 5, 20, 30);
                    }
                } else if (current instanceof AetheriumSectionScreen) {
                    decor(c, "separador", current.width / 2 - 80, 38, 160, 16);
                }
            });
        });
    }

    private static void ornament(DrawContext c, int x, int y, int w, int h) {
        for (int sx = 0; sx < 2; sx++) {
            for (int sy = 0; sy < 2; sy++) {
                int cx = sx == 0 ? x - 1 : x + w - 5;
                int cy = sy == 0 ? y - 1 : y + h;
                c.fill(cx, cy, cx + 6, cy + 1, 0xFFE8C77A);
                int vx = sx == 0 ? x - 1 : x + w;
                int vy = sy == 0 ? y - 1 : y + h - 5;
                c.fill(vx, vy, vx + 1, vy + 6, 0xFFE8C77A);
            }
        }
        int mid = x + w / 2;
        c.fill(mid - 2, y - 1, mid + 3, y, 0xFFA678E8);
        c.fill(mid - 1, y - 2, mid + 2, y + 1, 0xFFC9A8FF);
    }
}
