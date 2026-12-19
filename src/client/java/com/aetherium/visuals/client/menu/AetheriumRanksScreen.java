package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.profile.ProfileNetworking;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Adventurer ranks as emblem buttons, from F up to Mítico. */
public final class AetheriumRanksScreen extends Screen {
    // id, name, width and height of the picture, description
    private static final Object[][] RANKS = {
            {"f", "Rango F", 229, 256, "Recién registrado en el gremio."},
            {"e", "Rango E", 239, 256, "Aprendiz: encargos sencillos."},
            {"d", "Rango D", 240, 256, "Aventurero: cacerías y escoltas."},
            {"c", "Rango C", 241, 256, "Veterano: mazmorras y expediciones."},
            {"b", "Rango B", 248, 256, "Experto: misiones de élite."},
            {"a", "Rango A", 241, 256, "Héroe: jefes y asedios."},
            {"s", "Rango S", 234, 256, "Leyenda viva del reino."},
            {"ss", "Rango SS", 253, 256, "Campeón reconocido en todos los mundos."},
            {"sss", "Rango SSS", 246, 256, "Entre los pocos que desafían a los dioses."},
            {"sssplus", "Rango SSS+", 256, 171, "El límite de lo mortal."},
            {"leyenda", "Leyenda", 256, 256, "Su nombre pasa a las crónicas."},
            {"mitico", "Mítico", 256, 256, "Más allá del rango: figura de mito."}};
    private final Screen parent;
    private int selected, left, top, w, h, cell;

    public AetheriumRanksScreen(Screen parent) {
        super(Text.literal("Rangos"));
        this.parent = parent;
        String mine = ProfileNetworking.rank.toLowerCase(Locale.ROOT).replace("rango", "").trim();
        for (int i = 0; i < RANKS.length; i++) {
            if (((String) RANKS[i][1]).toLowerCase(Locale.ROOT).replace("rango", "").trim().equals(mine)) selected = i;
        }
    }

    @Override
    protected void init() {
        w = Math.min(520, width - 12);
        h = Math.min(300, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        cell = Math.min(78, (h - 70) / 3);
        for (int i = 0; i < RANKS.length; i++) {
            int index = i;
            ButtonWidget b = addDrawableChild(new Emblem(index, left + 12 + (i % 4) * (cell + 4),
                    top + 34 + (i / 4) * (cell + 4)));
            b.setTooltip(Tooltip.of(Text.literal((String) RANKS[i][1])));
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b -> close())
                .dimensions(left + w - 92, top + h - 28, 80, 18).build());
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        AetheriumArt.draw(c, "Rangos", width, height);
        c.fill(left, top, left + w, top + h, 0xA00A0817);
        c.drawBorder(left, top, w, h, AetheriumTheme.current().accent);
    }

    private void emblem(DrawContext c, int index, int x, int y, int box) {
        double ratio = (int) RANKS[index][2] / (double) (int) RANKS[index][3];
        int dw = ratio >= 1 ? box : (int) (box * ratio), dh = ratio >= 1 ? (int) (box / ratio) : box;
        net.minecraft.util.Identifier id = net.minecraft.util.Identifier.of("aetherium",
                "textures/gui/ranks/" + RANKS[index][0] + ".png");
        c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, id,
                x + (box - dw) / 2, y + (box - dh) / 2, 0, 0, dw, dh, dw, dh);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        c.drawCenteredTextWithShadow(textRenderer, "✦ RANGOS DE AVENTURERO ✦", width / 2, top + 10, accent);
        int rx = left + 24 + 4 * (cell + 4);
        int big = Math.min(150, left + w - rx - 12);
        if (big > 40) {
            emblem(c, selected, rx + (left + w - rx - 12 - big) / 2, top + 36, big);
            int textY = top + 40 + big;
            c.drawCenteredTextWithShadow(textRenderer, (String) RANKS[selected][1], rx + (left + w - rx - 12) / 2, textY, accent);
            c.drawWrappedText(textRenderer, Text.literal((String) RANKS[selected][4]), rx, textY + 14,
                    left + w - rx - 12, 0xFFFFFFFF, true);
            boolean mine = ProfileNetworking.rank.toLowerCase(Locale.ROOT).contains(
                    ((String) RANKS[selected][1]).toLowerCase(Locale.ROOT).replace("rango ", ""));
            c.drawWrappedText(textRenderer, Text.literal(mine && !ProfileNetworking.rank.isBlank()
                            ? "Tu rango actual." : "Descripción de propuesta; el servidor define los requisitos."),
                    rx, textY + 46, left + w - rx - 12, mine ? 0xFF8CFF9C : 0xFFB0A8C0, true);
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private final class Emblem extends ButtonWidget {
        private final int index;

        Emblem(int index, int x, int y) {
            super(x, y, cell, cell, Text.literal((String) RANKS[index][1]), b -> selected = ((Emblem) b).index,
                    DEFAULT_NARRATION_SUPPLIER);
            this.index = index;
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            int accent = AetheriumTheme.current().accent;
            boolean on = index == selected || isSelected();
            c.fillGradient(getX(), getY(), getX() + width, getY() + height, on ? 0xE0382C62 : 0xC0140F28, 0xE00A0817);
            c.drawBorder(getX(), getY(), width, height, on ? 0xFFFFFFFF : accent);
            emblem(c, index, getX() + 3, getY() + 3, width - 6);
        }
    }
}
