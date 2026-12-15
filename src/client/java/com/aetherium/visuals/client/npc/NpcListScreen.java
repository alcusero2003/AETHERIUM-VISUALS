package com.aetherium.visuals.client.npc;

import com.aetherium.visuals.client.menu.AetheriumPortraits;
import com.aetherium.visuals.client.menu.AetheriumTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** AETHERIUM — NPC & VILLAGER SYSTEM: paged list with search and filters. */
public final class NpcListScreen extends Screen {
    private static final String[] FILTERS = {"Todos", "Civiles", "Militares", "En el mundo"};
    private static final int PER_PAGE = 8;
    private static int filter;
    private static String query = "";
    private final Screen parent;
    private TextFieldWidget search;
    private int left, top, w, h;

    public NpcListScreen(Screen parent) {
        super(Text.literal("NPC"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        w = Math.min(460, width - 12);
        h = Math.min(290, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        NpcNetworking.onChange = () -> {};
        search = new TextFieldWidget(textRenderer, left + 12, top + 30, 170, 16, Text.literal("Buscar"));
        search.setPlaceholder(Text.literal("Nombre, profesión o facción..."));
        search.setText(query);
        addDrawableChild(search);
        button("Buscar", left + 188, top + 29, 60, () -> ask(0));
        button(FILTERS[filter], left + 254, top + 29, 90, null);
        button("Actualizar", left + w - 82, top + 29, 70, () -> ask(NpcNetworking.page));
        for (int i = 0; i < PER_PAGE; i++) {
            addDrawableChild(new Card(i, left + 12 + (i % 2) * ((w - 28) / 2 + 4), top + 54 + (i / 2) * 46, (w - 28) / 2));
        }
        button("Anterior", left + 12, top + h - 28, 80, () -> ask(NpcNetworking.page - 1));
        button("Siguiente", left + w - 92, top + h - 28, 80, () -> ask(NpcNetworking.page + 1));
        button("Volver", left + w / 2 - 40, top + h - 28, 80, this::close);
        if (NpcNetworking.listStatus < 0) ask(0);
    }

    private ButtonWidget button(String label, int x, int y, int width, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(Text.literal(label), btn -> {
            if (action != null) {
                action.run();
            } else {
                filter = (filter + 1) % FILTERS.length;
                btn.setMessage(Text.literal(FILTERS[filter]));
                ask(0);
            }
        }).dimensions(x, y, width, 18).build();
        return addDrawableChild(b);
    }

    private void ask(int page) {
        query = search.getText();
        NpcNetworking.requestList(Math.max(0, page), query, filter); // the server clamps the page
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (search.isFocused() && (key == 257 || key == 335)) { // Enter
            ask(0);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(c, 0, 0, width, height);
        c.fill(left, top, left + w, top + h, 0xE00E0C1E);
        c.drawBorder(left, top, w, h, theme.accent);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        NpcNetworking.onChange = () -> {};
        super.render(c, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        c.drawCenteredTextWithShadow(textRenderer, "✦ NPC & ALDEANOS ✦", width / 2, top + 10, accent);
        AetheriumPortraits.decor(c, "separador", width / 2 - 70, top + 19, 140, 10);
        String problem = NpcNetworking.statusText(NpcNetworking.listStatus);
        if (!problem.isEmpty()) {
            c.drawCenteredTextWithShadow(textRenderer, problem, width / 2, top + h / 2, 0xFFFF9C9C);
        } else if (NpcNetworking.listStatus == 0 && NpcNetworking.entries.isEmpty()) {
            c.drawCenteredTextWithShadow(textRenderer, "No hay personajes con ese filtro.", width / 2, top + h / 2, 0xFFC9C2D8);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Página " + (NpcNetworking.page + 1) + " de " + NpcNetworking.pages
                + " · " + NpcNetworking.total + " personajes", width / 2, top + h - 40, 0xFFE8E1D0);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private final class Card extends ButtonWidget {
        private final int slot;

        Card(int slot, int x, int y, int width) {
            super(x, y, width, 42, Text.empty(), b -> ((Card) b).open(), DEFAULT_NARRATION_SUPPLIER);
            this.slot = slot;
        }

        private NpcNetworking.Entry entry() {
            return slot < NpcNetworking.entries.size() ? NpcNetworking.entries.get(slot) : null;
        }

        private void open() {
            NpcNetworking.Entry entry = entry();
            if (entry == null) return;
            NpcNetworking.requestDetail(entry.id());
            client.setScreen(new NpcDetailScreen(NpcListScreen.this, entry));
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            NpcNetworking.Entry e = entry();
            active = e != null && NpcNetworking.listStatus == 0;
            if (e == null || NpcNetworking.listStatus != 0) return;
            int accent = AetheriumTheme.current().accent;
            boolean on = isSelected();
            c.fillGradient(getX(), getY(), getX() + width, getY() + height, on ? 0xF0584486 : 0xE01E1938, 0xF0090814);
            c.drawBorder(getX(), getY(), width, height, on ? 0xFFFFFFFF : accent);
            c.fill(getX() + 4, getY() + 4, getX() + 7, getY() + height - 4, e.loaded() ? 0xFF6BE58C : 0xFF6A6480);
            c.enableScissor(getX() + 10, getY() + 2, getX() + width - 3, getY() + height - 2);
            c.drawTextWithShadow(textRenderer, e.name(), getX() + 11, getY() + 5, accent);
            c.drawTextWithShadow(textRenderer, NpcNetworking.pretty(e.profession()) + " · "
                    + (e.military() ? "Militar" : "Civil") + " · " + e.quality(), getX() + 11, getY() + 16, 0xFFFFFFFF);
            String where = e.world().isEmpty() ? "Sin ubicación" : e.world() + " " + e.x() + ", " + e.y() + ", " + e.z();
            c.drawTextWithShadow(textRenderer, NpcNetworking.pretty(e.order()) + " · " + where, getX() + 11, getY() + 28, 0xFFC9C2D8);
            c.disableScissor();
        }
    }
}
