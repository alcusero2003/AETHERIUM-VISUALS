package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class AetheriumSkillPickerScreen extends Screen {
    private static final int GOLD = 0xFFD8B45A;
    private final int slot;
    private int left, top;

    public AetheriumSkillPickerScreen(int slot) {
        super(Text.literal("Elegir habilidad"));
        this.slot = slot;
    }

    @Override
    protected void init() {
        left = (width - 340) / 2;
        top = (height - 230) / 2;
        if (client != null && client.player != null) {
            client.player.networkHandler.sendChatCommand("habilidad menu");
        }
        int index = 0;
        for (SkillMenuState.Skill skill : SkillMenuState.skills) {
            final SkillMenuState.Skill selected = skill;
            int column = index % 2;
            int row = index / 2;
            boolean unlocked = SkillMenuState.level >= skill.unlockLevel();
            String label = skill.name() + (unlocked ? "" : "  [Nivel " + skill.unlockLevel() + "]");
            ButtonWidget button = ButtonWidget.builder(Text.literal(label), b -> {
                if (client != null && client.player != null) {
                    client.player.networkHandler.sendChatCommand("habilidad asignar " + slot + " " + selected.id());
                    client.player.networkHandler.sendChatCommand("habilidad menu");
                    client.setScreen(new AetheriumSkillsScreen());
                }
            }).dimensions(left + 10 + column * 160, top + 48 + row * 48, 154, 38).build();
            button.active = unlocked;
            button.setTooltip(Tooltip.of(Text.literal(skill.description() + " | Coste: " +
                    skill.energyCost() + " energía | Recarga: " + skill.cooldown() + " s")));
            addDrawableChild(button);
            index++;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver a las ranuras"), b ->
                client.setScreen(new AetheriumSkillsScreen()))
                .dimensions(left + 10, top + 194, 154, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.fillGradient(left, top, left + 340, top + 230, 0xF01B1438, 0xF0090914);
        context.drawBorder(left, top, 340, 230, GOLD);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 12, GOLD);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(SkillMenuState.className + " • Ranura " + slot + " • Nivel " + SkillMenuState.level),
                width / 2, top + 30, 0xFFE8E1D0);
        if (SkillMenuState.skills.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("Esperando datos de tu clase desde el servidor..."),
                    width / 2, top + 105, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            client.setScreen(new AetheriumSkillsScreen());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
