package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;

/**
 * Dresses every container (chests, furnaces, crafting table, anvil, enchanting table, loom...)
 * with the AETHERIUM look. It only draws; slot positions and behaviour are vanilla's.
 */
public final class AetheriumContainerSkin {
    private static boolean enabled = true;

    private AetheriumContainerSkin() {}

    public static void toggle() {
        enabled = !enabled;
    }

    public static boolean enabled() {
        return enabled;
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AetheriumSectionScreen && screen.getTitle().getString().equals("Ajustes")) {
                net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(
                        net.minecraft.client.gui.widget.ButtonWidget.builder(
                                        net.minecraft.text.Text.literal("Mesas decoradas sí/no"), b -> toggle())
                                .dimensions(screen.width / 2 - 70, 150, 140, 20).build());
            }
            if (!(screen instanceof HandledScreen<?> handled) || screen instanceof AetheriumInventoryScreen
                    || screen instanceof AetheriumStationScreen
                    || screen instanceof CreativeInventoryScreen) return;
            ScreenEvents.afterRender(screen).register((current, c, mouseX, mouseY, delta) -> {
                if (enabled) draw(c, handled);
            });
        });
    }

    private static void draw(DrawContext c, HandledScreen<?> screen) {
        HandledScreenAccessor a = (HandledScreenAccessor) screen;
        int x = a.aetherium$x(), y = a.aetherium$y(), w = a.aetherium$width(), h = a.aetherium$height();
        int accent = AetheriumTheme.current().accent;
        c.getMatrices().push();
        c.getMatrices().translate(0, 0, 1); // above the vanilla panel, below items and tooltips
        c.fillGradient(x, y, x + w, y + h, 0x70382A66, 0x70120C26);
        for (Slot slot : screen.getScreenHandler().slots) {
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            c.fill(sx, sy, sx + 18, sy + 18, 0x80080612);
            c.drawBorder(sx, sy, 18, 18, 0xB0000000 | (accent & 0x00FFFFFF));
        }
        c.getMatrices().pop();
        // Ornamental frame outside the panel.
        c.drawBorder(x - 3, y - 3, w + 6, h + 6, accent);
        c.drawBorder(x - 5, y - 5, w + 10, h + 10, 0x80E8C77A);
        for (int i = 0; i < 4; i++) {
            int cx = x + (i % 2 == 0 ? -7 : w + 3), cy = y + (i < 2 ? -7 : h + 3);
            c.fill(cx, cy, cx + 4, cy + 4, 0xFFE8C77A);
            c.fill(cx + 1, cy + 1, cx + 3, cy + 3, 0xFFA678E8);
        }
        AetheriumPortraits.decor(c, "separador", x + w / 2 - 50, y - 14, 100, 9);
    }
}
