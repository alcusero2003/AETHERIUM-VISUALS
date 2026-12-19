package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;

/** Thumbnail gallery to pick the background style. */
public final class AetheriumGalleryScreen extends Screen {
    private final Screen parent;
    private int cellW, cellH, left;

    public AetheriumGalleryScreen(Screen parent) {
        super(Text.literal("Estilos"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // 4 x 4 grid of 16:9 thumbnails that fits any GUI size.
        cellH = (height - 66) / ((AetheriumArt.Art.values().length + 3) / 4);
        cellW = Math.min((width - 16) / 4, cellH * 16 / 9);
        left = (width - cellW * 4) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Automático"), b -> pick(null))
                .dimensions(width / 2 - 104, height - 26, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b -> close())
                .dimensions(width / 2 + 4, height - 26, 100, 20).build());
    }

    private void pick(AetheriumArt.Art art) {
        AetheriumArt.choose(art);
        close();
    }

    private int indexAt(double mouseX, double mouseY) {
        if (mouseX < left || mouseY < 30) return -1;
        int col = (int) (mouseX - left) / cellW;
        int row = (int) (mouseY - 30) / cellH;
        int i = row * 4 + col;
        return col < 4 && i < AetheriumArt.Art.values().length ? i : -1;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fillGradient(0, 0, width, height, 0xFF191330, 0xFF07060F);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        int hovered = indexAt(mouseX, mouseY);
        AetheriumArt.Art[] arts = AetheriumArt.Art.values();
        for (int i = 0; i < arts.length; i++) {
            int x = left + (i % 4) * cellW + 2;
            int y = 30 + (i / 4) * cellH + 2;
            int w = cellW - 4;
            int h = cellH - 4;
            c.drawTexture(RenderLayer::getGuiTextured, arts[i].thumb, x, y, 0, 0, w, h, w, h);
            boolean selected = arts[i] == AetheriumArt.chosen();
            c.drawBorder(x - 1, y - 1, w + 2, h + 2, i == hovered ? 0xFFFFFFFF : selected ? accent : 0xFF4A4266);
        }
        String title = hovered >= 0 ? arts[hovered].label : "Elige un estilo";
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, accent);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = indexAt(mouseX, mouseY);
        if (button == 0 && i >= 0) {
            pick(AetheriumArt.Art.values()[i]);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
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
