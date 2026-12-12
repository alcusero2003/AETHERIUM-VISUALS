package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class AetheriumSkillsScreen extends Screen {
    private static final int GOLD = 0xFFD8B45A;
    private int left, top;

    public AetheriumSkillsScreen() {
        super(Text.literal("Habilidades"));
    }

    @Override
    protected void init() {
        left = (width - 300) / 2;
        top = (height - 220) / 2;
        if (client != null && client.player != null) {
            client.player.networkHandler.sendChatCommand("habilidad menu");
        }
        for (int slot = 1; slot <= 9; slot++) {
            final int selected = slot;
            int x = left + 12 + ((slot - 1) % 3) * 94;
            int y = top + 48 + ((slot - 1) / 3) * 43;
            addDrawableChild(ButtonWidget.builder(Text.literal("Ranura " + slot), b ->
                    client.setScreen(new AetheriumSkillPickerScreen(selected)))
                    .dimensions(x, y, 86, 34).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b ->
                client.setScreen(new AetheriumInventoryScreen()))
                .dimensions(left + 12, top + 190, 86, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.fillGradient(left, top, left + 300, top + 220, 0xF01B1438, 0xF0090914);
        context.drawBorder(left, top, 300, 220, GOLD);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 12, GOLD);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(SkillMenuState.className + "  •  Nivel " + SkillMenuState.level),
                width / 2, top + 30, 0xFFE8E1D0);
        for (int slot = 1; slot <= 9; slot++) {
            int x = left + 12 + ((slot - 1) % 3) * 94;
            int y = top + 48 + ((slot - 1) / 3) * 43;
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal(SkillMenuState.equippedName(slot)), x + 43, y + 37, 0xFFC9C2D8);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            client.setScreen(new AetheriumInventoryScreen());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
