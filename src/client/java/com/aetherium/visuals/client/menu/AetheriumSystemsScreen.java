package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Unified client-side entry point for the five AETHERIUM world systems. */
public final class AetheriumSystemsScreen extends Screen {
    private static final String[][] SYSTEMS = {
            {"ECONOMÍA AC", "Moneda, cuentas, bancos, tiendas, mercados y subastas."},
            {"PORTALES", "Conexiones permanentes, mundos de constelaciones y accesos."},
            {"GRIETAS", "Expediciones temporales, dificultad, jefes y clasificación."},
            {"DIVINIDADES", "Observación, notificaciones, pactos y conversaciones autorizadas."},
            {"CIVILIZACIONES", "Población, diplomacia, comercio, dinastías y territorios."},
            {"MERCADOS NPC", "Comerciantes de civilizaciones, stock persistente y compras validadas por Paper."}
    };
    private final Screen parent;
    private int selected;

    public AetheriumSystemsScreen(Screen parent) {
        super(Text.literal("AETHERIUM · Sistemas"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(150, (width - 40) / 2);
        int startX = width / 2 - buttonWidth - 4;
        int y = Math.max(55, height / 2 - 68);
        for (int i = 0; i < SYSTEMS.length; i++) {
            final int index = i;
            int x = i % 2 == 0 ? startX : width / 2 + 4;
            int rowY = y + (i / 2) * 27;
            addDrawableChild(ButtonWidget.builder(Text.literal(SYSTEMS[i][0]), button -> selected = index)
                    .dimensions(x, rowY, buttonWidth, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), button -> close())
                .dimensions(width / 2 - 45, height - 32, 90, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(context, 0, 0, width, height);
        int panelWidth = Math.min(440, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(24, height / 2 - 100);
        context.fill(left, top, left + panelWidth, top + 174, 0xE00E0C1E);
        context.drawBorder(left, top, panelWidth, 174, theme.accent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        context.drawCenteredTextWithShadow(textRenderer, "✦ SISTEMAS DE AETHERIUM ✦", width / 2, 30, accent);
        int panelWidth = Math.min(440, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(24, height / 2 - 100);
        context.drawCenteredTextWithShadow(textRenderer, SYSTEMS[selected][0], width / 2, top + 105, accent);
        context.drawCenteredTextWithShadow(textRenderer, SYSTEMS[selected][1], width / 2, top + 120, 0xFFE8E1D0);
        context.drawCenteredTextWithShadow(textRenderer,
                "La autoridad de datos y acciones pertenece al servidor.", width / 2, top + 145, 0xFFB9B1C9);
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
