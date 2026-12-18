package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.mixin.SlotPositionAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BlastFurnaceScreen;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.GrindstoneScreen;
import net.minecraft.client.gui.screen.ingame.SmithingScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.packet.c2s.play.RenameItemC2SPacket;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.client.gui.screen.ingame.FurnaceScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.SmokerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.AbstractFurnaceScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

/**
 * Own screens for work stations. They reuse the vanilla handler, so the server still validates
 * every click; only the layout and the drawing are ours. They open when the block is used.
 */
public final class AetheriumStationScreen<T extends ScreenHandler> extends HandledScreen<T> {
    public enum Kind { CRAFT, FURNACE, BLAST, SMOKER, CHEST, BREW, ANVIL, GRIND, SMITH }
    private static final int GOLD = 0xFFE8C77A;
    private final Kind kind;
    private final int rows;
    private int[][] original;
    private TextFieldWidget nameField;
    private net.minecraft.item.ItemStack lastInput = net.minecraft.item.ItemStack.EMPTY;

    public AetheriumStationScreen(T handler, PlayerInventory inventory, Text title, Kind kind, int rows) {
        super(handler, inventory, title);
        this.kind = kind;
        this.rows = rows;
    }

    /** Swaps the vanilla screen for ours the moment the player opens the block. */
    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AetheriumStationScreen) return;
            Kind kind = null;
            int rows = 0;
            if (screen instanceof CraftingScreen) kind = Kind.CRAFT;
            else if (screen instanceof FurnaceScreen) kind = Kind.FURNACE;
            else if (screen instanceof BlastFurnaceScreen) kind = Kind.BLAST;
            else if (screen instanceof SmokerScreen) kind = Kind.SMOKER;
            else if (screen instanceof BrewingStandScreen) kind = Kind.BREW;
            else if (screen instanceof AnvilScreen) kind = Kind.ANVIL;
            else if (screen instanceof GrindstoneScreen) kind = Kind.GRIND;
            else if (screen instanceof SmithingScreen) kind = Kind.SMITH;
            else if (screen instanceof GenericContainerScreen chest) {
                kind = Kind.CHEST;
                rows = chest.getScreenHandler().getRows();
            }
            if (kind == null || client.player == null) return;
            Kind chosen = kind;
            int chosenRows = rows;
            client.execute(() -> {
                if (client.currentScreen != screen) return;
                @SuppressWarnings({"unchecked", "rawtypes"})
                HandledScreen<?> ours = new AetheriumStationScreen(((HandledScreen<?>) screen).getScreenHandler(),
                        client.player.getInventory(), screen.getTitle(), chosen, chosenRows);
                client.setScreen(ours);
            });
        });
    }

    @Override
    protected void init() {
        backgroundWidth = 200;
        backgroundHeight = mainY() + 66 + 34;
        moveSlots();
        super.init();
        titleX = 10;
        titleY = 8;
        playerInventoryTitleY = -100; // hide the vanilla caption
        if (kind == Kind.ANVIL) {
            nameField = new TextFieldWidget(textRenderer, x + 24, y + 28, 150, 14, Text.literal("Nombre"));
            nameField.setMaxLength(50);
            nameField.setChangedListener(text -> {
                if (handler instanceof AnvilScreenHandler anvil && !handler.slots.get(0).getStack().isEmpty()) {
                    anvil.setNewItemName(text);
                    client.player.networkHandler.sendPacket(new RenameItemC2SPacket(text));
                }
            });
            addDrawableChild(nameField);
        }
    }

    private void place(int index, int sx, int sy) {
        SlotPositionAccessor slot = (SlotPositionAccessor) handler.slots.get(index);
        slot.aetherium$setX(sx);
        slot.aetherium$setY(sy);
    }

    private void moveSlots() {
        if (original == null) {
            original = new int[handler.slots.size()][];
            for (int i = 0; i < original.length; i++) {
                Slot s = handler.slots.get(i);
                original[i] = new int[]{s.x, s.y};
            }
        }
        int mainY = mainY();
        int main = handler.slots.size() - 36;
        switch (kind) {
            case CRAFT -> {
                place(0, 140, 52);
                for (int i = 0; i < 9; i++) place(1 + i, 24 + i % 3 * 20, 30 + i / 3 * 20);
            }
            case CHEST -> {
                for (int i = 0; i < rows * 9; i++) place(i, 10 + i % 9 * 20, 24 + i / 9 * 20);
            }
            case BREW -> {
                place(3, 90, 26);   // ingredient
                place(4, 20, 30);   // blaze powder
                place(0, 50, 86);
                place(1, 90, 100);
                place(2, 130, 86);  // bottles
            }
            case ANVIL -> {
                place(0, 30, 54);
                place(1, 80, 54);
                place(2, 150, 54);
            }
            case GRIND -> {
                place(0, 44, 30);
                place(1, 44, 62);
                place(2, 140, 46);
            }
            case SMITH -> {
                place(0, 20, 44);
                place(1, 60, 44);
                place(2, 100, 44);
                place(3, 160, 44);
            }
            default -> {
                place(0, 40, 30);
                place(1, 40, 84);
                place(2, 140, 56);
            }
        }
        for (int i = 0; i < 27; i++) place(main + i, 10 + i % 9 * 20, mainY + i / 9 * 20);
        for (int i = 0; i < 9; i++) place(main + 27 + i, 10 + i * 20, mainY + 66);
    }

    private int mainY() {
        return switch (kind) {
            case CHEST -> 24 + rows * 20 + 12;
            case BREW -> 130;
            case ANVIL -> 112;
            case GRIND, SMITH -> 104;
            default -> 118;
        };
    }

    private int outputId() {
        return switch (kind) {
            case CRAFT -> 0;
            case SMITH -> 3;
            case CHEST, BREW -> -1;
            default -> 2;
        };
    }

    @Override
    public void removed() {
        if (original != null) {
            for (int i = 0; i < original.length; i++) place(i, original[i][0], original[i][1]);
        }
        super.removed();
    }

    private int accent() {
        return switch (kind) {
            case FURNACE -> 0xFFFF9A3C;
            case BLAST -> 0xFF7FC4FF;
            case SMOKER -> 0xFF9BE27A;
            case CRAFT -> GOLD;
            case BREW -> 0xFF6FE3C1;
            case ANVIL -> 0xFFFF6B5A;
            case GRIND -> 0xFFB8C2D8;
            case SMITH -> 0xFFFFC857;
            default -> 0xFFA678E8;
        };
    }

    private String artSection() {
        return switch (kind) {
            case CRAFT, GRIND, SMITH -> "Forja";
            case FURNACE, ANVIL -> "Facciones";
            case BLAST -> "Bestiario";
            case SMOKER -> "Mundo";
            case BREW -> "Habilidades";
            default -> "Clanes";
        };
    }

    private String icon() {
        return switch (kind) {
            case CRAFT -> "menu_forja";
            case CHEST -> "menu_inventario";
            case BLAST -> "menu_mundo";
            case SMOKER -> "menu_bestiario";
            default -> "menu_rangos";
        };
    }

    private void well(DrawContext c, int sx, int sy, int border, boolean large) {
        int size = large ? 26 : 20, off = large ? 5 : 2;
        int x0 = x + sx - off, y0 = y + sy - off;
        c.fill(x0, y0, x0 + size, y0 + size, 0xE0141026);
        c.fill(x0 + 1, y0 + 1, x0 + size - 1, y0 + 2, 0x30FFFFFF);
        c.drawBorder(x0, y0, size, size, border);
    }

    @Override
    protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
        int accent = accent();
        // Full screen illustration; the panel stays translucent so it shows through.
        AetheriumArt.draw(c, artSection(), width, height);
        c.fillGradient(x, y, x + backgroundWidth, y + backgroundHeight, 0xCC191433, 0xDD0A0817);
        c.drawBorder(x, y, backgroundWidth, backgroundHeight, accent);
        c.drawBorder(x + 3, y + 3, backgroundWidth - 6, backgroundHeight - 6, 0x80000000 | accent & 0xFFFFFF);
        for (int i = 0; i < 4; i++) {
            int cx = x + (i % 2 == 0 ? -1 : backgroundWidth - 5), cy = y + (i < 2 ? -1 : backgroundHeight - 5);
            c.fill(cx, cy, cx + 6, cy + 6, GOLD);
        }
        AetheriumPortraits.decor(c, "menu_" + icon().substring(5), x + backgroundWidth - 30, y + 5, 22, 22);
        AetheriumPortraits.decor(c, "separador", x + 30, y + 19, backgroundWidth - 90, 8);
        for (Slot slot : handler.slots) {
            boolean big = slot.id == outputId();
            well(c, slot.x, slot.y, accent, big);
        }
        switch (kind) {
            case CRAFT -> {
                c.drawTextWithShadow(textRenderer, "→", x + 108, y + 59, GOLD);
                c.drawTextWithShadow(textRenderer, "Ingredientes", x + 24, y + 22, 0xFFB0A8C0);
            }
            case CHEST -> c.drawTextWithShadow(textRenderer, "Tu mochila", x + 10, y + 24 + rows * 20 + 1, 0xFFB0A8C0);
            case BREW -> brew(c, accent);
            case ANVIL -> anvil(c, accent);
            case GRIND -> {
                // Grindstone wheel between the inputs and the result.
                c.fill(x + 84, y + 34, x + 124, y + 74, 0xFF2A2440);
                c.drawBorder(x + 84, y + 34, 40, 40, accent);
                c.fill(x + 100, y + 50, x + 108, y + 58, accent);
                c.drawTextWithShadow(textRenderer, "→", x + 118, y + 52, GOLD);
                c.drawTextWithShadow(textRenderer, "Desencantar", x + 70, y + 80, 0xFFB0A8C0);
            }
            case SMITH -> {
                c.drawTextWithShadow(textRenderer, "+", x + 44, y + 48, accent);
                c.drawTextWithShadow(textRenderer, "+", x + 84, y + 48, accent);
                c.drawTextWithShadow(textRenderer, "→", x + 132, y + 48, GOLD);
                c.drawTextWithShadow(textRenderer, "Plantilla · Base · Material", x + 14, y + 72, 0xFFB0A8C0);
            }
            default -> furnace(c, accent);
        }
        c.fill(x + 10, y + backgroundHeight - 28, x + 190, y + backgroundHeight - 27, 0x60FFFFFF & accent | 0x60000000);
    }

    private void brew(DrawContext c, int accent) {
        if (!(handler instanceof BrewingStandScreenHandler b)) return;
        // Cauldron under the three bottles; bubbles rise while brewing.
        c.fill(x + 34, y + 112, x + 166, y + 124, 0xFF16222E);
        c.drawBorder(x + 34, y + 112, 132, 12, accent);
        int fuel = Math.min(20, b.getFuel());
        c.fill(x + 14, y + 56, x + 34, y + 62, 0xFF1A1230);
        c.fill(x + 14, y + 56, x + 14 + fuel, y + 62, 0xFFFFC857);
        c.drawBorder(x + 13, y + 55, 22, 8, accent);
        int time = b.getBrewTime();
        c.fill(x + 96, y + 50, x + 104, y + 98, 0xFF1A1230);
        if (time > 0) {
            int h = (int) (48 * (1 - time / 400f));
            c.fillGradient(x + 96, y + 98 - h, x + 104, y + 98, 0xFFB8FFF0, accent);
            for (int i = 0; i < 6; i++) {
                int by = y + 96 - (int) ((System.currentTimeMillis() / 40 + i * 9) % 46);
                c.fill(x + 60 + i * 16, by + 20, x + 62 + i * 16, by + 22, 0xAA6FE3C1);
            }
        }
        c.drawBorder(x + 95, y + 49, 10, 50, accent);
        c.drawTextWithShadow(textRenderer, "Combustible", x + 8, y + 68, 0xFFB0A8C0);
    }

    private void anvil(DrawContext c, int accent) {
        c.drawTextWithShadow(textRenderer, "+", x + 62, y + 58, accent);
        c.drawTextWithShadow(textRenderer, "→", x + 118, y + 58, GOLD);
        if (handler instanceof AnvilScreenHandler a && a.getLevelCost() > 0) {
            boolean can = client.player.getAbilities().creativeMode || client.player.experienceLevel >= a.getLevelCost();
            c.drawTextWithShadow(textRenderer, "Coste: " + a.getLevelCost() + " niveles", x + 30, y + 84,
                    can ? 0xFF9BE27A : 0xFFFF6B6B);
        }
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();
        if (kind == Kind.ANVIL && nameField != null) {
            var input = handler.slots.get(0).getStack();
            if (!net.minecraft.item.ItemStack.areEqual(input, lastInput)) {
                lastInput = input.copy();
                nameField.setText(input.isEmpty() ? "" : input.getName().getString());
                nameField.setEditable(!input.isEmpty());
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        // While naming an item, E and the number keys must not act on the inventory.
        if (nameField != null && nameField.isFocused() && key != 256) {
            nameField.keyPressed(key, scan, modifiers);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void furnace(DrawContext c, int accent) {
        if (!(handler instanceof AbstractFurnaceScreenHandler f)) return;
        // Flame between input and fuel, arrow towards the output.
        int fx = x + 42, fy = y + 52, fh = 24;
        c.fill(fx, fy, fx + 14, fy + fh, 0xFF1A1230);
        int lit = f.isBurning() ? Math.max(2, (int) (fh * f.getFuelProgress())) : 0;
        c.fillGradient(fx, fy + fh - lit, fx + 14, fy + fh, 0xFFFFE08A, accent);
        c.drawBorder(fx - 1, fy - 1, 16, fh + 2, accent);
        int ax = x + 70, aw = 56;
        c.fill(ax, y + 62, ax + aw, y + 70, 0xFF1A1230);
        c.fillGradient(ax, y + 62, ax + (int) (aw * f.getCookProgress()), y + 70, 0xFFFFFFFF, accent);
        c.drawBorder(ax - 1, y + 61, aw + 2, 10, accent);
    }

    @Override
    protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
        c.drawTextWithShadow(textRenderer, title, titleX, titleY, accent());
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        drawMouseoverTooltip(c, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
