package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.mixin.SlotPositionAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Rarity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

/** Real player inventory with AETHERIUM slot layout; vanilla click logic is kept. */
public final class AetheriumInventoryScreen extends InventoryScreen {
    private static final int GOLD = 0xFFE8C77A, PURPLE = 0xFFA678E8;
    private static final String[] SECTIONS = {"Razas", "Clases", "Habilidades", "Misiones",
            "Facciones", "Clanes", "Rangos", "Forja", "Mundo", "Perfil", "Dioses", "Bestiario", "Monturas", "Comercio", "Ajustes"};
    private final java.util.List<ButtonWidget> nav = new java.util.ArrayList<>();
    private int[][] original;
    private TextFieldWidget search;
    private ButtonWidget filterButton;
    private static final String[] FILTERS = {"Todo", "Equipo", "Útiles", "Comida", "Bloques"};
    private int filter;

    public AetheriumInventoryScreen() {
        super(requirePlayer());
    }

    private static PlayerEntity requirePlayer() {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) throw new IllegalStateException("AETHERIUM inventory requires an active player");
        return player;
    }

    @Override
    protected void init() {
        if (client.player.isCreative()) {
            super.init();
            return;
        }
        backgroundWidth = 440;
        backgroundHeight = 260;
        moveSlots();
        super.init();
        nav.clear();
        for (int i = 0; i <= SECTIONS.length; i++) {
            String label = i < SECTIONS.length ? SECTIONS[i] : "Tema";
            nav.add(addDrawableChild(new NavButton(label)));
        }
        String typed = search == null ? "" : search.getText();
        search = new TextFieldWidget(textRenderer, 0, 0, 146, 14, Text.literal("Buscar"));
        search.setPlaceholder(Text.literal("Buscar objeto..."));
        search.setText(typed);
        addDrawableChild(search);
        filterButton = addDrawableChild(ButtonWidget.builder(Text.literal(FILTERS[filter]), b -> {
            filter = (filter + 1) % FILTERS.length;
            b.setMessage(Text.literal(FILTERS[filter]));
        }).dimensions(0, 0, 46, 14).build());
        placeButtons();
    }

    private boolean matches(net.minecraft.item.ItemStack stack) {
        boolean equip = stack.contains(net.minecraft.component.DataComponentTypes.EQUIPPABLE);
        return switch (filter) {
            case 1 -> equip;
            case 2 -> stack.isDamageable() && !equip; // tools and weapons
            case 3 -> stack.contains(net.minecraft.component.DataComponentTypes.FOOD);
            case 4 -> stack.getItem() instanceof net.minecraft.item.BlockItem;
            default -> true;
        };
    }

    // Follows the panel when the recipe book moves it.
    private void placeButtons() {
        if (search != null) search.setPosition(x + 200, y + 134);
        if (filterButton != null) filterButton.setPosition(x + 150, y + 134);
        for (int i = 0; i < nav.size(); i++) {
            nav.get(i).setPosition(x + 307 + (i % 2) * 65, y + 24 + (i / 2) * 13);
        }
    }

    private void moveSlots() {
        if (original == null) {
            original = new int[handler.slots.size()][];
            for (int i = 0; i < original.length; i++) {
                Slot s = handler.slots.get(i);
                original[i] = new int[]{s.x, s.y};
            }
        }
        for (int i = 0; i <= 45; i++) {
            if (i == 0) place(i, 250, 63);
            else if (i <= 4) place(i, 170 + (i - 1) % 2 * 22, 52 + (i - 1) / 2 * 22);
            else if (i <= 8) place(i, 11, 30 + (i - 5) * 22);
            else if (i <= 35) place(i, 150 + (i - 9) % 9 * 22, 154 + (i - 9) / 9 * 22);
            else if (i <= 44) place(i, 150 + (i - 36) * 22, 228);
            else place(i, 110, 30);
        }
    }

    private void place(int index, int sx, int sy) {
        SlotPositionAccessor slot = (SlotPositionAccessor) handler.slots.get(index);
        slot.aetherium$setX(sx);
        slot.aetherium$setY(sy);
    }

    @Override
    public void removed() {
        if (original != null) {
            for (int i = 0; i < original.length; i++) place(i, original[i][0], original[i][1]);
        }
        super.removed();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        AetheriumArt.draw(context, "Perfil", width, height);
        drawBackground(context, delta, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        placeButtons();
        int accent = AetheriumTheme.current().accent;
        // Translucent panel so the illustration shows through.
        context.fillGradient(x, y, x + backgroundWidth, y + backgroundHeight, 0xD2161230, 0xD20A0817);
        context.drawBorder(x, y, backgroundWidth, backgroundHeight, accent);
        context.drawBorder(x + 3, y + 3, backgroundWidth - 6, backgroundHeight - 6, 0x80FFFFFF & accent | 0x80000000);
        corners(context, accent);
        plate(context, 6, 25, 29, 94, accent);      // armour
        plate(context, 105, 24, 24, 74, PURPLE);    // off hand, ring and bag
        plate(context, 164, 36, 118, 58, accent);   // crafting
        plate(context, 144, 148, 208, 66, accent);  // backpack
        plate(context, 144, 222, 208, 26, accent);  // quick bar

        // Character frame with a soft light behind the model.
        context.fillGradient(x + 32, y + 28, x + 100, y + 148, 0x50A678E8, 0x10000000);
        context.fillGradient(x + 33, y + 129, x + 99, y + 147, 0x00000000, 0x60E8C77A);
        context.drawBorder(x + 32, y + 28, 68, 120, accent);
        context.drawBorder(x + 30, y + 26, 72, 124, 0x60E8C77A);
        for (int[] c : new int[][]{{30, 26}, {99, 26}, {30, 147}, {99, 147}}) {
            context.fill(x + c[0], y + c[1], x + c[0] + 3, y + c[1] + 3, 0xFFE8C77A);
        }

        for (Slot slot : handler.slots) {
            var stack = slot.getStack();
            // Rare items get their vanilla rarity colour.
            int border = stack.isEmpty() || stack.getRarity() == Rarity.COMMON
                    ? accent : 0xFF000000 | stack.getRarity().getFormatting().getColorValue();
            boolean hover = mouseX >= x + slot.x && mouseX < x + slot.x + 16
                    && mouseY >= y + slot.y && mouseY < y + slot.y + 16;
            well(context, slot.x, slot.y, hover ? 0xFFFFFFFF : border, hover);
            if (slot.inventory == client.player.getInventory() && slot.getIndex() <= 8) {
                context.drawCenteredTextWithShadow(textRenderer, String.valueOf(slot.getIndex() + 1),
                        x + slot.x + 8, y + slot.y + 19, 0xFFB0A8C0);
            }
        }
        // Ring and bag slots stay locked until the server can store them.
        well(context, 110, 52, PURPLE, false);
        well(context, 110, 74, PURPLE, false);
        AetheriumPortraits.decor(context, "menu_comercio", x + 111, y + 53, 14, 14);
        AetheriumPortraits.decor(context, "menu_inventario", x + 111, y + 75, 14, 14);
        InventoryScreen.drawEntity(context, x + 33, y + 29, x + 99, y + 147,
                48, 0.0625F, mouseX, mouseY, client.player);
    }

    private void plate(DrawContext context, int px, int py, int w, int h, int border) {
        context.fill(x + px, y + py, x + px + w, y + py + h, 0x90090714);
        context.drawBorder(x + px, y + py, w, h, border & 0x00FFFFFF | 0x90000000);
    }

    private void corners(DrawContext context, int accent) {
        int[][] at = {{0, 0, 1, 1}, {backgroundWidth, 0, -1, 1}, {0, backgroundHeight, 1, -1},
                {backgroundWidth, backgroundHeight, -1, -1}};
        for (int[] c : at) {
            int cx = x + c[0], cy = y + c[1];
            context.fill(cx, cy, cx + 14 * c[2], cy + 2 * c[3], 0xFFE8C77A);
            context.fill(cx, cy, cx + 2 * c[2], cy + 14 * c[3], 0xFFE8C77A);
            context.fill(cx + 5 * c[2], cy + 5 * c[3], cx + 8 * c[2], cy + 8 * c[3], PURPLE);
        }
        context.fill(x + backgroundWidth / 2 - 3, y - 1, x + backgroundWidth / 2 + 4, y + 2, PURPLE);
        context.fill(x + backgroundWidth / 2 - 1, y - 3, x + backgroundWidth / 2 + 2, y + 4, 0xFFC9A8FF);
    }

    private void well(DrawContext context, int sx, int sy, int border, boolean hover) {
        int x0 = x + sx - 2, y0 = y + sy - 2;
        context.fill(x0, y0, x0 + 20, y0 + 20, hover ? 0xF0382C62 : 0xE0141026);
        context.fill(x0 + 1, y0 + 1, x0 + 19, y0 + 2, 0x30FFFFFF);   // light edge, top
        context.fill(x0 + 1, y0 + 1, x0 + 2, y0 + 19, 0x30FFFFFF);   // light edge, left
        context.fill(x0 + 1, y0 + 18, x0 + 19, y0 + 19, 0x60000000); // shadow, bottom
        context.drawBorder(x0, y0, 20, 20, border);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        String query = search == null ? "" : search.getText().trim().toLowerCase(java.util.Locale.ROOT);
        if (!query.isEmpty() || filter != 0) {
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, 300);
            for (Slot slot : handler.slots) {
                String name = slot.getStack().getName().getString().toLowerCase(java.util.Locale.ROOT);
                if (slot.getStack().isEmpty() || !name.contains(query) || !matches(slot.getStack())) {
                    context.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xB0000000);
                }
            }
            context.getMatrices().pop();
        }
        context.drawCenteredTextWithShadow(textRenderer, "✦ AETHERIUM ✦", backgroundWidth / 2, 10, GOLD);
        context.drawTextWithShadow(textRenderer, "Fabricación", 170, 38, GOLD);
        context.drawTextWithShadow(textRenderer, "→", 230, 67, GOLD);
        var player = client.player;
        String[] info = {player.getName().getString(),
                "Vida: " + Math.round(player.getHealth()),
                "Nivel MC: " + player.experienceLevel,
                "Armadura: " + player.getArmor(),
                "Raza: " + CharacterMenuState.raceName, "Clase: " + CharacterMenuState.className, "Dinero: —"};
        for (int i = 0; i < info.length; i++) {
            context.drawTextWithShadow(textRenderer, info[i], 12, 156 + i * 13, 0xFFF0EAF7);
        }
    }

    private void open(String section) {
        if (client == null || client.player == null) return;
        client.player.closeHandledScreen(); // returns crafting items before leaving
        var back = new AetheriumInventoryScreen();
        if (AetheriumMenu.openServerScreen(client, section, back)) return;
        if (section.equals("Rangos")) {
            client.setScreen(new AetheriumRanksScreen(back));
            return;
        }
        client.setScreen(AetheriumCatalogScreen.has(section)
                ? new AetheriumCatalogScreen(back, section) : new AetheriumSectionScreen(back, section));
    }

    @Override
    public void close() {
        if (client != null && client.player != null) client.player.closeHandledScreen();
    }

    // While typing, E and the number keys must not close or move anything.
    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (search != null && search.isFocused() && key != 256) {
            search.keyPressed(key, scan, modifiers);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** Themed section button, drawn by the mod instead of the vanilla texture. */
    private final class NavButton extends ButtonWidget {
        NavButton(String label) {
            super(0, 0, 63, 12, Text.literal(label.equals("Tema") ? "Color" : label), b -> {
                if (label.equals("Tema")) AetheriumTheme.next();
                else open(label);
            }, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            int accent = AetheriumTheme.current().accent;
            boolean on = isSelected();
            c.fill(getX(), getY(), getX() + width, getY() + height, on ? 0xF0584080 : 0xE01C1736);
            c.fill(getX(), getY(), getX() + (on ? 4 : 2), getY() + height, accent);
            c.drawBorder(getX(), getY(), width, height, on ? 0xFFFFFFFF : 0x80FFFFFF & accent);
            c.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + width / 2 + 1,
                    getY() + 2, 0xFFFFFFFF);
        }
    }
}
