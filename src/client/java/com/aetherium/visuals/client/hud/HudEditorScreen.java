package com.aetherium.visuals.client.hud;

import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Drag the panel to move it; buttons change what it shows. */
public final class HudEditorScreen extends Screen {
    private final Screen parent;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 65;
        int row = 0;
        toggle(left, row++, () -> "HUD: " + yes(AetheriumHud.visible), () -> AetheriumHud.visible = !AetheriumHud.visible);
        for (int i = 0; i < AetheriumHud.FIELDS.length; i++) {
            int index = i;
            toggle(left, row++, () -> AetheriumHud.FIELDS[index] + ": " + yes(AetheriumHud.shown[index]),
                    () -> AetheriumHud.shown[index] = !AetheriumHud.shown[index]);
        }
        toggle(left, row++, () -> "Tamaño: " + AetheriumHud.scale + "%",
                () -> AetheriumHud.scale = AetheriumHud.scale >= 150 ? 75 : AetheriumHud.scale + 25);
        toggle(left, row++, () -> "Fondo: " + AetheriumHud.opacity + "%",
                () -> AetheriumHud.opacity = AetheriumHud.opacity >= 100 ? 10 : AetheriumHud.opacity + 30);
        toggle(left, row++, () -> "Avisos: " + yes(AetheriumHud.notifications),
                () -> AetheriumHud.notifications = !AetheriumHud.notifications);
        addDrawableChild(ButtonWidget.builder(Text.literal("Guardar y volver"), b -> close())
                .dimensions(width / 2 - 70, 24 + 8 * 20 + 6, 140, 18).build());
    }

    private static String yes(boolean value) {
        return value ? "sí" : "no";
    }

    private void toggle(int left, int row, Supplier<String> label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(width / 2 - 140 + (row / 8) * 142, 24 + (row % 8) * 20, 138, 18).build());
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xB0080812);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Arrastra el panel para moverlo", width / 2, 10, 0xFFE8C77A);
        if (AetheriumHud.visible) AetheriumHud.draw(c);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        // Dragging outside the button column moves the panel.
        if (Math.abs(mouseX - width / 2.0) > 70) {
            AetheriumHud.x = (int) mouseX;
            AetheriumHud.y = (int) mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public void close() {
        AetheriumHud.save();
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
