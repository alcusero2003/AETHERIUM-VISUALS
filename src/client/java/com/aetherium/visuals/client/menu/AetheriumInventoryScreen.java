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
            nav.add(addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                if (label.equals("Tema")) AetheriumTheme.next();
                else open(label);
            }).dimensions(0, 0, 63, 14).build()));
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
            case 2 -> stack.isDamageable() && !equip;
            case 3 -> stack.contains(net.minecraft.component.DataComponentTypes.FOOD);
            case 4 -> stack.getItem() instanceof net.minecraft.item.BlockItem;
            default -> true;
        };
    }

    private void placeButtons() {
        if (search != null) search.setPosition(x + 200, y + 134);
        if (filterButton != null) filterButton.setPosition(x + 150, y + 134);
        for (int i = 0; i < nav.size(); i++) {
            nav.get(i).setPosition(x + 307 + (i % 2) * 65, y + 24 + (i / 2) * 15);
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
        context.fillGradient(0, 0, width, height, 0xF019172D, 0xF0080A14);
        drawBackground(context, delta, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        placeButtons();
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(context, x, y, backgroundWidth, backgroundHeight);
        context.drawBorder(x + 3, y + 3, backgroundWidth - 6, backgroundHeight - 6, theme.accent);
        context.drawBorder(x + 32, y + 28, 68, 120, theme.accent);
        context.fill(x + 148, y + 222, x + 346, y + 223, theme.accent);
        for (Slot slot : handler.slots) {
            var stack = slot.getStack();
            int border = stack.isEmpty() || stack.getRarity() == Rarity.COMMON
                    ? theme.accent : 0xFF000000 | stack.getRarity().getFormatting().getColorValue();
            well(context, slot.x, slot.y, border);
        }
        well(context, 110, 52, PURPLE);
        well(context, 110, 74, PURPLE);
        context.drawTextWithShadow(textRenderer, "○", x + 115, y + 56, PURPLE);
        context.drawTextWithShadow(textRenderer, "▣", x + 115, y + 78, PURPLE);
        InventoryScreen.drawEntity(context, x + 33, y + 29, x + 99, y + 147,
                48, 0.0625F, mouseX, mouseY, client.player);
    }

    private void well(DrawContext context, int sx, int sy, int border) {
        context.fill(x + sx - 2, y + sy - 2, x + sx + 18, y + sy + 18, 0xE0141026);
        context.drawBorder(x + sx - 2, y + sy - 2, 20, 20, border);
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
                "Raza: —", "Clase: —", "Dinero: —"};
        for (int i = 0; i < info.length; i++) {
            context.drawTextWithShadow(textRenderer, info[i], 12, 156 + i * 13, 0xFFF0EAF7);
        }
    }

    private void open(String section) {
        if (client == null || client.player == null) return;
        client.player.closeHandledScreen();
        switch (section) {
            case "Razas" -> { client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.RACES)); return; }
            case "Clases" -> { client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.CLASSES)); return; }
            case "Perfil" -> { client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.PROFILE)); return; }
            case "Habilidades" -> { client.setScreen(new AetheriumSkillsScreen()); return; }
            default -> { }
        }
        var back = new AetheriumInventoryScreen();
        client.setScreen(AetheriumCatalogScreen.has(section)
                ? new AetheriumCatalogScreen(back, section) : new AetheriumSectionScreen(back, section));
    }

    @Override
    public void close() {
        if (client != null && client.player != null) client.player.closeHandledScreen();
    }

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
}