package com.aetherium.visuals.client.civilization;

import com.aetherium.visuals.client.menu.AetheriumTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/** Client presentation for server-authoritative civilization snapshots. */
public final class CivilizationScreen extends Screen {
    public record Snapshot(String name, String government, long population, String relation,
                            String ruler, String status) {}
    private static volatile List<Snapshot> snapshots = List.of();
    private final Screen parent;
    private int left, top, panelWidth, panelHeight;

    public CivilizationScreen(Screen parent) {
        super(Text.literal("Civilizaciones"));
        this.parent = parent;
    }

    /** Replace the visible snapshot after the server validates the player's access. */
    public static void updateSnapshots(List<Snapshot> next) {
        snapshots = next == null ? List.of() : List.copyOf(next);
    }

    @Override protected void init() {
        panelWidth = Math.min(500, width - 16);
        panelHeight = Math.min(320, height - 16);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Actualizar"), b -> {
            if (client != null && client.player != null) client.player.networkHandler.sendChatCommand("civilizaciones");
        }).dimensions(left + panelWidth - 160, top + panelHeight - 28, 76, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> close())
                .dimensions(left + panelWidth - 76, top + panelHeight - 28, 64, 18).build());
    }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        AetheriumTheme.current().draw(c, 0, 0, width, height);
        c.fill(left, top, left + panelWidth, top + panelHeight, 0xE0090C1B);
        c.drawBorder(left, top, panelWidth, panelHeight, AetheriumTheme.current().accent);
    }

    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, "✦ CIVILIZACIONES INTERDIMENSIONALES ✦",
                width / 2, top + 10, AetheriumTheme.current().accent);
        List<Snapshot> current = snapshots;
        if (current.isEmpty()) {
            c.drawCenteredTextWithShadow(textRenderer, "No hay datos de civilizaciones disponibles.",
                    width / 2, top + panelHeight / 2, 0xFFB8B5C8);
            return;
        }
        int y = top + 40;
        for (Snapshot s : current.subList(0, Math.min(current.size(), 8))) {
            c.fill(left + 12, y - 3, left + panelWidth - 12, y + 27, 0xAA211B37);
            c.drawTextWithShadow(textRenderer, s.name() + " · " + s.government(),
                    left + 20, y, AetheriumTheme.current().accent);
            c.drawTextWithShadow(textRenderer, "Población: " + s.population() + " · " + s.relation()
                            + " · Gobernante: " + s.ruler(),
                    left + 20, y + 11, 0xFFE9E4F1);
            c.drawTextWithShadow(textRenderer, s.status(), left + panelWidth - 116, y + 11, 0xFF9FE2B0);
            y += 34;
        }
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
