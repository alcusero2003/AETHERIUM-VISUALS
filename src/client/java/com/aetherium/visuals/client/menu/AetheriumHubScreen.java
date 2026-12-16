package com.aetherium.visuals.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Full screen main menu with a scrollable, extensible grid. */
public final class AetheriumHubScreen extends Screen {
    private static final java.nio.file.Path ANIMATIONS_OFF = net.fabricmc.loader.api.FabricLoader
            .getInstance().getConfigDir().resolve("aetherium_no_animations");
    private static boolean animations = !java.nio.file.Files.exists(ANIMATIONS_OFF);
    // name, description
    private static final String[][] SECTIONS = {
            {"Perfil", "Tu aventurero"}, {"Inventario", "Objetos y fabricación"},
            {"Razas", "Linajes"}, {"Clases", "Roles de combate"},
            {"Habilidades", "Técnicas y magia"}, {"Misiones", "Encargos"},
            {"Clanes", "Clanes y gremios"}, {"Facciones", "Bandos"},
            {"Rangos", "Rango de aventurero"}, {"Forja", "Estado de tu equipo"},
            {"Bestiario", "Criaturas"}, {"Monturas", "Monturas"},
            {"Comercio", "Tiendas"}, {"Mundo", "Dónde estás"},
            {"Dioses", "Divinidades"}, {"Ajustes", "Tema y animaciones"}
    };
    private static final java.nio.file.Path FAVORITES = net.fabricmc.loader.api.FabricLoader
            .getInstance().getConfigDir().resolve("aetherium_favorites.txt");
    private final java.util.Set<String> favorites = new java.util.LinkedHashSet<>();
    private final List<Card> cards = new ArrayList<>();
    private TextFieldWidget search;
    private static final String[] TABS = {"Todo", "Personaje", "Mundo", "Social", "Otros"};
    private static int tab;
    private static final int GRID_TOP = 64;

    private static String category(String name) {
        return switch (name) {
            case "Perfil", "Inventario", "Razas", "Clases", "Habilidades", "Rangos", "Forja" -> "Personaje";
            case "Mundo", "Bestiario", "Monturas", "Misiones", "Dioses" -> "Mundo";
            case "Clanes", "Facciones", "Comercio", "NPC" -> "Social";
            default -> "Otros";
        };
    }
    private long openedAt;
    private double turn;
    private int zoom = 70, scroll, rows, visibleRows, rowHeight, cardWidth;

    public AetheriumHubScreen() {
        super(Text.literal("AETHERIUM"));
    }

    private int leftWidth() {
        return Math.max(110, width / 3);
    }

    @Override
    protected void init() {
        openedAt = Util.getMeasuringTimeMs();
        cards.clear();
        favorites.clear();
        try {
            favorites.addAll(java.nio.file.Files.readAllLines(FAVORITES));
        } catch (java.io.IOException ignored) {
            // No favourites saved yet.
        }
        String typed = search == null ? "" : search.getText();
        search = new TextFieldWidget(textRenderer, 8, 10, Math.min(130, leftWidth() - 20), 16, Text.literal("Buscar"));
        search.setPlaceholder(Text.literal("Buscar..."));
        search.setText(typed);
        search.setChangedListener(text -> {
            scroll = 0;
            layout();
        });
        addDrawableChild(search);
        cardWidth = (width - leftWidth() - 18) / 4;
        rowHeight = Math.max(36, Math.min(56, (height - GRID_TOP - 28) / 4));
        for (String[] s : SECTIONS) add(s[0], s[1], s[0].toLowerCase(Locale.ROOT), () -> open(s[0]));
        for (AetheriumSections.Section extra : AetheriumSections.extra()) {
            add(extra.name(), extra.description(), extra.icon(), extra.action());
        }
        visibleRows = Math.max(1, (height - GRID_TOP - 28) / rowHeight);
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            int tabWidth = Math.min(86, (cardWidth * 4 - 8) / TABS.length);
            addDrawableChild(new TabButton(leftWidth() + i * (tabWidth + 2), 38, tabWidth, 18, TABS[i], index));
        }
        layout();
    }

    private void add(String name, String description, String icon, Runnable action) {
        Card card = new Card(cardWidth - 6, rowHeight - 6, name, icon, action);
        card.setTooltip(Tooltip.of(Text.literal(description)));
        cards.add(addDrawableChild(card));
    }

    // Favourites first, then the usual order; the search hides the rest.
    private void layout() {
        String wanted = search.getText().trim().toLowerCase(Locale.ROOT);
        List<Card> shown = new ArrayList<>();
        for (Card card : cards) {
            card.visible = false;
            String cardName = card.getMessage().getString();
            boolean inTab = tab == 0 || TABS[tab].equals(category(cardName));
            if (inTab && cardName.toLowerCase(Locale.ROOT).contains(wanted)) shown.add(card);
        }
        shown.sort(java.util.Comparator.comparingInt(c -> c.favorite() ? 0 : 1));
        rows = (shown.size() + 3) / 4;
        scroll = Math.max(0, Math.min(scroll, rows - visibleRows));
        for (int i = 0; i < shown.size(); i++) {
            int row = i / 4 - scroll;
            shown.get(i).visible = row >= 0 && row < visibleRows;
            shown.get(i).setPosition(leftWidth() + (i % 4) * cardWidth, GRID_TOP + row * rowHeight);
        }
    }

    private void toggleFavorite(String name) {
        if (!favorites.remove(name)) favorites.add(name);
        try {
            java.nio.file.Files.write(FAVORITES, favorites);
        } catch (java.io.IOException ignored) {
            // Kept until the menu closes.
        }
        layout();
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
        if (rows > visibleRows) {
            int track = visibleRows * rowHeight - 6, bar = width - 12;
            int thumb = Math.max(14, track * visibleRows / rows);
            int top = GRID_TOP + (track - thumb) * scroll / (rows - visibleRows);
            c.fill(bar, GRID_TOP, bar + 4, GRID_TOP + track, 0x90100C20);
            c.fill(bar, top, bar + 4, top + thumb, accent);
            if (scroll < rows - visibleRows) {
                c.drawCenteredTextWithShadow(textRenderer, "▼ Más abajo: usa la rueda",
                        leftWidth() + cardWidth * 2, GRID_TOP + visibleRows * rowHeight - 3, accent);
            }
        }
        if (client.player == null) return;
        int right = leftWidth() - 11;
        int center = (9 + right) / 2;
        InventoryScreen.drawEntity(c, 9, 35, right, height - 44, zoom, 0.0625F,
                (float) (center - turn), height / 2F, client.player);
        c.drawCenteredTextWithShadow(textRenderer, client.player.getName().getString(),
                center, height - 40, accent);
        String race = CharacterMenuState.raceName, job = CharacterMenuState.className;
        boolean known = race != null && !race.isBlank() && !race.startsWith("Sin ") && !race.equals("—");
        if (known) {
            c.drawCenteredTextWithShadow(textRenderer, race + (job == null || job.startsWith("Sin ") ? "" : " · " + job),
                    center, height - 29, 0xFFE8E1D0);
        }
        c.drawTextWithShadow(textRenderer, "Arrastra para girar · rueda: zoom · clic derecho: favorito",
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
        if (rows > visibleRows && vertical != 0) {
            scroll -= (int) Math.signum(vertical);
            layout();
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        // While typing in the search box, E is just a letter.
        if (search.isFocused() && key != 256) {
            search.keyPressed(key, scan, modifiers);
            return true;
        }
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

    private final class TabButton extends ButtonWidget {
        private final int index;

        TabButton(int x, int y, int w, int h, String label, int index) {
            super(x, y, w, h, Text.literal(label), b -> {
                tab = index;
                scroll = 0;
                layout();
            }, DEFAULT_NARRATION_SUPPLIER);
            this.index = index;
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            int accent = AetheriumTheme.current().accent;
            boolean current = tab == index;
            c.fillGradient(getX(), getY(), getX() + width, getY() + height,
                    current ? 0xF05A4690 : isSelected() ? 0xE0382C62 : 0xD01A1632, 0xE00A0916);
            c.fill(getX(), getY() + height - 2, getX() + width, getY() + height, current ? accent : 0x60FFFFFF & accent);
            c.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + width / 2, getY() + 5,
                    current ? 0xFFFFFFFF : 0xFFC9C2D8);
        }
    }

    private final class Card extends ButtonWidget {
        private final String icon;

        Card(int w, int h, String name, String icon, Runnable action) {
            super(0, 0, w, h, Text.literal(name), b -> action.run(), DEFAULT_NARRATION_SUPPLIER);
            this.icon = icon;
        }

        boolean favorite() {
            return favorites.contains(getMessage().getString());
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 1 && visible && isMouseOver(mouseX, mouseY)) {
                toggleFavorite(getMessage().getString());
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            int accent = AetheriumTheme.current().accent;
            boolean on = isSelected();
            int x = getX(), y = getY();
            c.fillGradient(x, y, x + width, y + height, on ? 0xF0584486 : 0xD81E1938, 0xEC090814);
            c.fillGradient(x + 2, y + 2, x + width - 2, y + height / 2, on ? 0x40FFFFFF : 0x18FFFFFF, 0x00FFFFFF);
            c.drawBorder(x, y, width, height, on ? 0xFFFFFFFF : accent);
            int free = height - 12;
            int size = Math.min(Math.min(free - 2, width - 8), 40);
            if (size >= 12) {
                int grow = on && animations ? 2 : 0;
                AetheriumPortraits.decor(c, "menu_" + icon, x + (width - size - grow) / 2,
                        y + 1 + (free - size - grow) / 2, size + grow, size + grow);
            }
            if (favorite()) c.drawTextWithShadow(textRenderer, "★", x + 4, y + 4, 0xFFFFD45A);
            c.fill(x + 1, y + height - 13, x + width - 1, y + height - 1, 0x80000000);
            c.drawCenteredTextWithShadow(textRenderer, getMessage(), x + width / 2, y + height - 11, 0xFFFFFFFF);
        }
    }
}
