package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Full screen main menu. */
public final class AetheriumHubScreen extends Screen {
    private static final java.nio.file.Path ANIMATIONS_OFF = net.fabricmc.loader.api.FabricLoader
            .getInstance().getConfigDir().resolve("aetherium_no_animations");
    private static boolean animations = !java.nio.file.Files.exists(ANIMATIONS_OFF);
    // name, symbol, description
    private static final String[][] SECTIONS = {
            {"Perfil", "☺", "Tu aventurero"}, {"Inventario", "▣", "Objetos y fabricación"},
            {"Razas", "❦", "Linajes"}, {"Clases", "⚔", "Roles de combate"},
            {"Habilidades", "✦", "Técnicas y magia"}, {"Misiones", "❢", "Encargos"},
            {"Clanes", "⚑", "Clanes y gremios"}, {"Facciones", "☯", "Bandos"},
            {"Rangos", "★", "Rango de aventurero"}, {"Forja", "⚒", "Estado de tu equipo"},
            {"Bestiario", "☠", "Criaturas"}, {"Monturas", "♞", "Monturas"},
            {"Comercio", "◈", "Tiendas"}, {"Mundo", "◎", "Dónde estás"},
            {"Dioses", "☀", "Divinidades"}, {"Ajustes", "⚙", "Tema y animaciones"}
    };
    private long openedAt;
    private double turn;
    private int zoom = 70;

    public AetheriumHubScreen() {
        super(Text.literal("AETHERIUM"));
    }

    private int leftWidth() {
        return Math.max(110, width / 3);
    }

    @Override
    protected void init() {
        openedAt = Util.getMeasuringTimeMs();
        int x0 = leftWidth();
        int w = (width - x0 - 12) / 4;
        int h = Math.max(24, Math.min(56, (height - 70) / 4));
        for (int i = 0; i < SECTIONS.length; i++) {
            String[] s = SECTIONS[i];
            Card card = new Card(x0 + (i % 4) * w, 40 + (i / 4) * h, w - 6, h - 6, s[0], s[1]);
            card.setTooltip(Tooltip.of(Text.literal(s[2])));
            addDrawableChild(card);
        }
    }

    private void open(String section) {
        if (AetheriumMenu.openServerScreen(client, section, this)) return;
        if (section.equals("Inventario")) {
            client.setScreen(client.player.isCreative()
                    ? new InventoryScreen(client.player) : new AetheriumInventoryScreen());
        } else if (AetheriumCatalogScreen.has(section)) {
            client.setScreen(new AetheriumCatalogScreen(this, section));
        } else {
            client.setScreen(new AetheriumSectionScreen(this, section));
        }
    }

    public static void toggleAnimations() {
        animations = !animations;
        try {
            if (animations) java.nio.file.Files.deleteIfExists(ANIMATIONS_OFF);
            else java.nio.file.Files.writeString(ANIMATIONS_OFF, "");
        } catch (java.io.IOException ignored) {
            // The choice still applies until the game closes.
        }
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(c, 0, 0, width, height);
        if (animations) {
            long t = Util.getMeasuringTimeMs() / 60;
            for (int i = 0; i < 30; i++) {
                int px = Math.floorMod(i * 197, width);
                int py = height - (int) Math.floorMod(t + i * 41L, (long) height);
                c.fill(px, py, px + 2, py + 2, theme.accent & 0x88FFFFFF);
            }
        }
        c.drawBorder(8, 34, leftWidth() - 18, height - 62, theme.accent);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        c.drawCenteredTextWithShadow(textRenderer, "✦ A E T H E R I U M ✦", width / 2, 14, accent);
        if (client.player == null) return;
        int right = leftWidth() - 11;
        int center = (9 + right) / 2;
        InventoryScreen.drawEntity(c, 9, 35, right, height - 44, zoom, 0.0625F,
                (float) (center - turn), height / 2F, client.player);
        c.drawCenteredTextWithShadow(textRenderer, client.player.getName().getString(),
                center, height - 40, accent);
        c.drawTextWithShadow(textRenderer, "Arrastra para girar · rueda para acercar · E para cerrar",
                10, height - 18, 0xFFB0A8C0);
        if (animations) {
            float p = Math.min(1F, (Util.getMeasuringTimeMs() - openedAt) / 250F);
            if (p < 1F) {
                c.getMatrices().push();
                c.getMatrices().translate(0, 0, 400);
                c.fill(0, 0, width, height, (int) ((1F - p) * 255) << 24);
                c.getMatrices().pop();
            }
        }
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (x < leftWidth()) {
            turn = Math.max(-120, Math.min(120, turn + dx));
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (x < leftWidth()) {
            zoom = Math.max(30, Math.min(110, zoom + (int) (vertical * 5)));
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (client.options.inventoryKey.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private final class Card extends ButtonWidget {
        private final String symbol;

        Card(int x, int y, int w, int h, String name, String symbol) {
            super(x, y, w, h, Text.literal(name), b -> open(name), DEFAULT_NARRATION_SUPPLIER);
            this.symbol = symbol;
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            int accent = AetheriumTheme.current().accent;
            boolean active = isSelected();
            int x = getX(), y = getY() - (active && animations ? 2 : 0);
            c.fillGradient(x, y, x + width, y + height, active ? 0xF04A3A6A : 0xD01A1630, 0xE0080812);
            c.drawBorder(x, y, width, height, active ? 0xFFFFFFFF : accent);
            if (height >= 34) {
                c.drawCenteredTextWithShadow(textRenderer, symbol, x + width / 2, y + 6, accent);
            }
            c.drawCenteredTextWithShadow(textRenderer, getMessage(), x + width / 2, y + height - 12, 0xFFFFFFFF);
        }
    }
}