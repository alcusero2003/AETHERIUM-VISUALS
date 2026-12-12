package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Initial AETHERIUM menu shell.
 * The player model and illustrated sections will be integrated from the supplied
 * advanced screen implementation when its source is provided.
 */
public final class AetheriumInventoryScreen extends Screen {
    public AetheriumInventoryScreen() {
        super(Text.literal("AETHERIUM"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(420, this.width - 32);
        int buttonWidth = Math.min(180, panelWidth - 32);
        int buttonLeft = (this.width - buttonWidth) / 2;
        int firstY = this.height / 2 - 54;

        addDrawableChild(ButtonWidget.builder(Text.literal("Personaje"), button -> {})
                .dimensions(buttonLeft, firstY, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Razas"), button -> {})
                .dimensions(buttonLeft, firstY + 24, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Clases"), button -> {})
                .dimensions(buttonLeft, firstY + 48, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Mochila"), button -> {
                    if (client != null && client.player != null) {
                        client.setScreen(new InventoryScreen(client.player));
                    }
                })
                .dimensions(buttonLeft, firstY + 78, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), button -> close())
                .dimensions(buttonLeft, firstY + 108, buttonWidth, 20).build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_E) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int panelWidth = Math.min(420, this.width - 32);
        int panelHeight = Math.min(300, this.height - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xF0181722);
        context.fill(left, top, left + panelWidth, top + 2, 0xFFE5C879);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("༺ A E T H E R I U M ༻"),
                this.width / 2, top + 14, 0xFFFFE7A3);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Inventario del aventurero — interfaz inicial"),
                this.width / 2, top + 32, 0xFFE7E1D2);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
