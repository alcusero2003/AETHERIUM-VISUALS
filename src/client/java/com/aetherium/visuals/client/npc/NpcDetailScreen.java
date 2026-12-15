package com.aetherium.visuals.client.npc;

import com.aetherium.visuals.client.menu.AetheriumPortraits;
import com.aetherium.visuals.client.menu.AetheriumTheme;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** NPC sheet. Only the Information tab has data in the plugin today. */
public final class NpcDetailScreen extends Screen {
    private static final String[] TABS = {"Información", "Personalidad", "Memoria", "Diálogos",
            "Comportamiento", "Apariencia", "IA"};
    private final Screen parent;
    private final NpcNetworking.Entry summary;
    private int left, top, w, h;

    public NpcDetailScreen(Screen parent, NpcNetworking.Entry summary) {
        super(Text.literal(summary.name()));
        this.parent = parent;
        this.summary = summary;
    }

    @Override
    protected void init() {
        w = Math.min(460, width - 12);
        h = Math.min(290, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        int tabWidth = (w - 24) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            ButtonWidget tab = ButtonWidget.builder(Text.literal(TABS[i]), b -> {})
                    .dimensions(left + 12 + i * tabWidth, top + 30, tabWidth - 2, 18).build();
            if (i > 0) {
                tab.active = false;
                tab.setTooltip(Tooltip.of(Text.literal("Todavía no existe en el plugin")));
            }
            addDrawableChild(tab);
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b -> close())
                .dimensions(left + w / 2 - 40, top + h - 28, 80, 18).build());
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(c, 0, 0, width, height);
        c.fill(left, top, left + w, top + h, 0xE00E0C1E);
        c.drawBorder(left, top, w, h, theme.accent);
    }

    private void line(DrawContext c, int x, int y, String label, String value) {
        c.drawTextWithShadow(textRenderer, label + ": ", x, y, 0xFFC9C2D8);
        c.drawTextWithShadow(textRenderer, value, x + textRenderer.getWidth(label + ": "), y, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        c.drawCenteredTextWithShadow(textRenderer, "✦ " + summary.name() + " ✦", width / 2, top + 10, accent);
        AetheriumPortraits.decor(c, "separador", width / 2 - 70, top + 19, 140, 10);
        var d = NpcNetworking.detail;
        int y = top + 58, x1 = left + 16, x2 = left + w / 2 + 6;
        if (d == null) {
            String text = NpcNetworking.detailStatus < 0 ? "Pidiendo datos al servidor..."
                    : NpcNetworking.statusText(NpcNetworking.detailStatus);
            c.drawCenteredTextWithShadow(textRenderer, text, width / 2, top + h / 2, 0xFFE8E1D0);
            return;
        }
        if (!d.id().equals(summary.id())) return;
        c.enableScissor(left + 8, top + 52, left + w - 8, top + h - 34);
        line(c, x1, y, "Profesión", NpcNetworking.pretty(d.profession()));
        line(c, x1, y + 14, "Rango profesional", NpcNetworking.pretty(d.professionRank()));
        line(c, x1, y + 28, "Calidad", d.quality() + " (" + d.qualityXp() + " XP)");
        line(c, x1, y + 42, "Estado social", NpcNetworking.pretty(d.social()));
        line(c, x1, y + 56, "Liberado", d.released() ? "Sí" : "No");
        line(c, x1, y + 70, "Facción", NpcNetworking.pretty(d.faction()));
        line(c, x1, y + 84, "Unidad", NpcNetworking.pretty(d.unit()));
        line(c, x1, y + 98, "Rango militar", NpcNetworking.pretty(d.militaryRank()));
        line(c, x1, y + 112, "Rol militar", NpcNetworking.pretty(d.militaryRole()));
        line(c, x2, y, "Orden actual", NpcNetworking.pretty(d.order()));
        line(c, x2, y + 14, "Mundo", d.world().isEmpty() ? "—" : d.world());
        line(c, x2, y + 28, "Posición", d.x() + ", " + d.y() + ", " + d.z());
        line(c, x2, y + 42, "Ruta", d.route() + " puntos");
        line(c, x2, y + 56, "Combate", d.combat() ? "Activado" : "Desactivado");
        line(c, x2, y + 70, "En el mundo", d.loaded() ? "Sí (cargado)" : "No (sin cargar)");
        line(c, x2, y + 84, "Propietario", d.owner().isEmpty() ? "—" : d.owner());
        line(c, x2, y + 98, "Creado", DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .format(Instant.ofEpochMilli(d.created()).atZone(ZoneId.systemDefault())));
        c.drawTextWithShadow(textRenderer, "Lealtad", x2, y + 112, 0xFFC9C2D8);
        int bar = w / 2 - 70;
        c.fill(x2 + 46, y + 113, x2 + 46 + bar, y + 121, 0xC0301A22);
        c.fill(x2 + 46, y + 113, x2 + 46 + (int) (bar * d.loyalty() / 100.0), y + 121, accent);
        c.disableScissor();
        c.drawCenteredTextWithShadow(textRenderer, "Historia, personalidad y memoria aún no existen en el plugin.",
                width / 2, top + h - 44, 0xFFB0A8C0);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
