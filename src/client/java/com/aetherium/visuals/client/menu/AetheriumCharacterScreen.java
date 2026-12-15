package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.network.CharacterMenuNetworking;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Profile plus searchable, paged cards for the server's races and classes. */
public final class AetheriumCharacterScreen extends Screen {
    public enum Tab { PROFILE, RACES, CLASSES }
    private static final int GOLD = 0xFFE8C77A, PER_PAGE = 6;
    private final Tab tab;
    private int page, left, top, panelWidth, panelHeight;
    private boolean requested;
    private String query = "", selectedId = "";
    private ButtonWidget choose;

    public AetheriumCharacterScreen(Tab tab) {
        super(Text.literal("AETHERIUM · Personaje"));
        this.tab = tab;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(430, width - 12);
        panelHeight = Math.min(300, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        choose = null;
        if (!requested) {
            requested = true;
            CharacterMenuNetworking.requestProfile();
        }
        button("Perfil", left + 10, top + 10, 70, () -> open(Tab.PROFILE));
        button("Razas", left + 86, top + 10, 70, () -> open(Tab.RACES));
        button("Clases", left + 162, top + 10, 70, () -> open(Tab.CLASSES));
        button("Volver", left + panelWidth - 82, top + 10, 72, () -> AetheriumMenu.back(client));
        if (tab == Tab.PROFILE) return;

        TextFieldWidget search = new TextFieldWidget(textRenderer, left + 12, top + 36, 160, 16, Text.literal("Buscar"));
        search.setPlaceholder(Text.literal("Buscar..."));
        search.setText(query);
        search.setChangedListener(text -> {
            query = text;
            page = 0;
        });
        addDrawableChild(search);

        int cardWidth = (panelWidth - 32) / 3;
        for (int i = 0; i < PER_PAGE; i++) {
            addDrawableChild(new Card(i, left + 12 + (i % 3) * (cardWidth + 4), top + 58 + (i / 3) * 44, cardWidth));
        }
        button("Anterior", left + 12, top + 148, 70, () -> page = Math.max(0, page - 1));
        button("Siguiente", left + panelWidth - 82, top + 148, 70,
                () -> page = Math.min(page + 1, pages() - 1));
        choose = button("Elegir", left + panelWidth - 92, top + panelHeight - 26, 80, () -> {
            if (selected() == null) return;
            CharacterMenuNetworking.select(tab == Tab.RACES ? "race" : "class", selectedId);
            CharacterMenuNetworking.requestProfile();
        });
    }

    private ButtonWidget button(String label, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 18).build());
    }

    private void open(Tab next) {
        if (client != null) client.setScreen(new AetheriumCharacterScreen(next));
    }

    public void refreshFromServer() {
        clearAndInit();
    }

    private List<CharacterMenuState.Option> filtered() {
        String wanted = query.trim().toLowerCase(Locale.ROOT);
        return (tab == Tab.RACES ? CharacterMenuState.races : CharacterMenuState.classes).stream()
                .filter(o -> o.name().toLowerCase(Locale.ROOT).contains(wanted)).toList();
    }

    private int pages() {
        return Math.max(1, (filtered().size() + PER_PAGE - 1) / PER_PAGE);
    }

    private CharacterMenuState.Option selected() {
        return filtered().stream().filter(o -> o.id().equals(selectedId)).findFirst().orElse(null);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.fillGradient(left, top, left + panelWidth, top + panelHeight, 0xF01B1438, 0xF0090914);
        context.drawBorder(left, top, panelWidth, panelHeight, GOLD);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (choose != null) choose.active = CharacterMenuState.canSelect && selected() != null;
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, "✦ Personaje", left + 244, top + 15, GOLD);
        if (tab == Tab.PROFILE) {
            String[] lines = {"Jugador: " + client.getSession().getUsername(),
                    "Raza: " + CharacterMenuState.raceName,
                    "Bonificación: " + CharacterMenuState.raceBonus,
                    "Pasiva racial: " + CharacterMenuState.racePassive,
                    "Clase: " + CharacterMenuState.className,
                    "Categoría: " + CharacterMenuState.classCategory,
                    "Nivel de clase: " + CharacterMenuState.classLevel + " · XP: " + CharacterMenuState.classXp,
                    "Activa: " + CharacterMenuState.classActive,
                    "Pasiva: " + CharacterMenuState.classPassive};
            context.fill(left + 10, top + 36, left + panelWidth - 10, top + 40 + lines.length * 18, 0xC0100C20);
            for (int i = 0; i < lines.length; i++) {
                context.drawTextWithShadow(textRenderer, lines[i], left + 16, top + 42 + i * 18, 0xFFFFFFFF);
            }
            // Current race and class, beside the text.
            int size = Math.min(92, (panelWidth - 250) / 2);
            if (size >= 40) {
                portraitFrame(context, true, CharacterMenuState.raceId, CharacterMenuState.raceName,
                        left + panelWidth - 2 * size - 24, top + 48, size);
                portraitFrame(context, false, CharacterMenuState.classId, CharacterMenuState.className,
                        left + panelWidth - size - 16, top + 48, size);
            }
            AetheriumPortraits.decor(context, "separador", left + 60, top + 44 + lines.length * 18, panelWidth - 120, 14);
            return;
        }
        int total = filtered().size();
        context.drawTextWithShadow(textRenderer, "Resultados: " + total, left + 180, top + 40, GOLD);
        context.drawCenteredTextWithShadow(textRenderer, "Página " + (Math.min(page, pages() - 1) + 1) + " de " + pages(),
                width / 2, top + 153, 0xFFFFFFFF);
        int bottom = top + panelHeight - 30;
        context.fill(left + 10, top + 170, left + panelWidth - 10, bottom, 0xD0100C20);
        CharacterMenuState.Option option = selected();
        int textX = left + 16;
        if (option != null) {
            boolean race = tab == Tab.RACES;
            int size = Math.min(128, bottom - top - 176);
            int px = left + 14, py = top + 173;
                        if (!AetheriumPortraits.draw(context, "portraits", race, option.id(), px, py, size)) {
                // Clearly marked fallback: the emblem and a note.
                AetheriumPortraits.draw(context, "icons", race, option.id(), px + size / 4, py + 4, size / 2);
                context.drawCenteredTextWithShadow(textRenderer, "Sin retrato", px + size / 2, py + size - 12, 0xFFFF9C9C);
            }
            context.drawBorder(px - 1, py - 1, size + 2, size + 2, GOLD);
            context.drawBorder(px - 3, py - 3, size + 6, size + 6, 0xFFA678E8);
            textX = px + size + 10;
        }
        context.enableScissor(left + 10, top + 170, left + panelWidth - 10, bottom);
        if (option == null) {
            String hint = total == 0 ? "No hay resultados del servidor." : "Elige una tarjeta para ver su ficha.";
            context.drawTextWithShadow(textRenderer, hint, textX, top + 175, 0xFFC9C2D8);
        } else {
            String info = option.description() + " " + option.detail() + " Pasiva: " + option.passive();
            AetheriumPortraits.draw(context, "icons", tab == Tab.RACES, option.id(), textX, top + 173, 16);
            context.drawTextWithShadow(textRenderer, option.name(), textX + 20, top + 177, GOLD);
            context.drawWrappedText(textRenderer, Text.literal(info), textX, top + 194,
                    left + panelWidth - 16 - textX, 0xFFFFFFFF, true);
        }
        context.disableScissor();
        if (!CharacterMenuState.canSelect) {
            context.drawTextWithShadow(textRenderer, "Sin permiso para elegir", left + 12, top + panelHeight - 21, 0xFFFF9C9C);
        }
    }

    private void portraitFrame(DrawContext c, boolean race, String id, String name, int x, int y, int size) {
        if (id == null || id.isBlank()) return;
        c.drawBorder(x - 2, y - 2, size + 4, size + 4, GOLD);
        if (!AetheriumPortraits.draw(c, "portraits", race, id, x, y, size)) {
            AetheriumPortraits.draw(c, "icons", race, id, x, y, size);
        }
        AetheriumPortraits.draw(c, "icons", race, id, x + size / 2 - 12, y + size + 6, 24);
        c.drawCenteredTextWithShadow(textRenderer, name, x + size / 2, y + size + 32, GOLD);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private final class Card extends ButtonWidget {
        private final int slot;

        Card(int slot, int x, int y, int w) {
            super(x, y, w, 40, Text.empty(), b -> ((Card) b).pick(), DEFAULT_NARRATION_SUPPLIER);
            this.slot = slot;
        }

        private CharacterMenuState.Option option() {
            int index = Math.min(page, pages() - 1) * PER_PAGE + slot;
            List<CharacterMenuState.Option> list = filtered();
            return index < list.size() ? list.get(index) : null;
        }

        private void pick() {
            CharacterMenuState.Option option = option();
            if (option != null) selectedId = option.id();
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            CharacterMenuState.Option option = option();
            active = option != null;
            if (option == null) return;
            setMessage(Text.literal(option.name()));
            boolean mine = option.id().equals(tab == Tab.RACES ? CharacterMenuState.raceId : CharacterMenuState.classId);
            int accent = AetheriumTheme.current().accent;
            boolean marked = option.id().equals(selectedId) || isSelected();
            c.fillGradient(getX(), getY(), getX() + width, getY() + height, marked ? 0xF0503C78 : 0xF0231C42, 0xF00C0A18);
            c.drawBorder(getX(), getY(), width, height, marked ? 0xFFFFFFFF : accent);
            c.enableScissor(getX() + 3, getY() + 2, getX() + width - 3, getY() + height - 2);
            AetheriumPortraits.draw(c, "icons", tab == Tab.RACES, option.id(), getX() + 4, getY() + 6, 28);
            c.drawTextWithShadow(textRenderer, option.name(), getX() + 36, getY() + 8, accent);
            c.drawTextWithShadow(textRenderer, mine ? "Actual" : option.description(), getX() + 36, getY() + 24,
                    mine ? 0xFF8CFF9C : 0xFFC9C2D8);
            c.disableScissor();
        }
    }
}
