package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.network.CharacterMenuNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class AetheriumInventoryScreen extends Screen {
    private static final String[] SECTIONS = {"Personaje", "Razas", "Clases", "Habilidades", "Forja", "Misiones",
            "Reinos", "Facciones", "Dioses", "Bestiario", "Monturas", "Comercio", "Clanes", "Ajustes"};
    private static final int GOLD = 0xFFD8B45A;
    private int left, top, panelWidth, panelHeight;

    public AetheriumInventoryScreen() { super(Text.literal("AETHERIUM")); }

    @Override protected void init() {
        panelWidth = Math.min(360, width - 8);
        panelHeight = Math.min(210, height - 8);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        for (int i = 0; i < SECTIONS.length; i++) {
            final int index = i;
            ButtonWidget button = ButtonWidget.builder(Text.literal(SECTIONS[i]), b -> {
                if (client == null) return;
                if (index == 0) client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.PROFILE));
                else if (index == 1) client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.RACES));
                else if (index == 2) client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.CLASSES));
                else if (index == 3) client.setScreen(new AetheriumSkillsScreen());
            }).dimensions(left + panelWidth - 140 + (i % 2) * 68, top + 24 + (i / 2) * 20, 66, 18).build();
            if (i > 3) button.active = false;
            addDrawableChild(button);
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Mochila"), b -> {
            if (client != null && client.player != null) client.setScreen(client.player.isCreative()
                    ? new net.minecraft.client.gui.screen.ingame.InventoryScreen(client.player) : new AetheriumBagScreen());
        }).dimensions(left + 8, top + panelHeight - 24, 90, 18).build());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.fillGradient(left, top, left + panelWidth, top + panelHeight, 0xF01B1438, 0xF0090914);
        context.drawBorder(left, top, panelWidth, panelHeight, GOLD);
        context.drawBorder(left + 8, top + 24, 90, panelHeight - 52, GOLD);
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 8, GOLD);
        if (client == null || client.player == null) return;
        net.minecraft.client.gui.screen.ingame.InventoryScreen.drawEntity(context, left + 9, top + 25,
                left + 97, top + panelHeight - 29, 55, 0.0625F, mouseX, mouseY, client.player);
        context.drawTextWithShadow(textRenderer, client.player.getName().getString(), left + 106, top + 30, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Nivel MC: " + client.player.experienceLevel, left + 106, top + 48, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "XP: " + Math.round(client.player.experienceProgress * 100) + "%", left + 106, top + 64, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Vida: " + Math.round(client.player.getHealth()), left + 106, top + 80, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Raza / clase: datos del servidor", left + 106, top + 110, GOLD);
        context.drawTextWithShadow(textRenderer, "Abre Personaje para ver tu perfil real.", left + 106, top + 128, 0xFFCCCCCC);
        context.drawTextWithShadow(textRenderer, "Rango, clan y divinidad son sistemas separados.", left + 106, top + 146, 0xFFCCCCCC);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (client != null && client.options.inventoryKey.matchesKey(keyCode, scanCode)) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override public boolean shouldPause() { return false; }
}