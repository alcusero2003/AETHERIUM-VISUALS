package com.aetherium.visuals.client.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public final class AetheriumBagScreen extends Screen {
    private static final int W = 320, H = 218;
    private int left, top;

    public AetheriumBagScreen() {
        super(Text.literal("MOCHILA"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        button("Menú", 24, b -> {
            if (client != null && client.player != null) {
                client.player.closeHandledScreen();
                client.setScreen(new AetheriumInventoryScreen());
            }
        });
        button("Clásico", 46, b -> {
            if (client != null && client.player != null) {
                client.setScreen(new InventoryScreen(client.player));
            }
        });
        addDrawableChild(ButtonWidget.builder(
                        Text.literal(AetheriumTheme.current().label), b -> {
                            AetheriumTheme.next();
                            b.setMessage(Text.literal(AetheriumTheme.current().label));
                        })
                .dimensions(left + 262, top + 68, 50, 18)
                .build());
    }

    private void button(String label, int y, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), action)
                .dimensions(left + 262, top + y, 50, 18).build());
    }

    // 0 resultado, 1-4 fabricación, 5-8 armadura, 9-35 mochila, 36-44 barra, 45 escudo
    private int[] position(int slot) {
        if (slot == 0) return new int[]{left + 232, top + 51};
        if (slot <= 4) return new int[]{left + 170 + (slot - 1) % 2 * 22,
                top + 40 + (slot - 1) / 2 * 22};
        if (slot <= 8) return new int[]{left + 10, top + 24 + (slot - 5) * 22};
        if (slot <= 35) return new int[]{left + 62 + (slot - 9) % 9 * 22,
                top + 120 + (slot - 9) / 9 * 22};
        if (slot <= 44) return new int[]{left + 62 + (slot - 36) * 22, top + 192};
        return new int[]{left + 118, top + 24};
    }

    private int slotAt(double x, double y) {
        for (int i = 0; i <= 45; i++) {
            int[] p = position(i);
            if (x >= p[0] && x < p[0] + 20 && y >= p[1] && y < p[1] + 20) return i;
        }
        return -1;
    }

    private void click(int slot, int button, SlotActionType type) {
        if (client != null && client.player != null && client.interactionManager != null) {
            client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId,
                    slot, button, type, client.player);
        }
    }

    private void box(DrawContext c, int x, int y, int border) {
        c.fill(x, y, x + 20, y + 20, 0xCC141026);
        c.drawBorder(x, y, 20, 20, border);
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        super.renderBackground(c, mouseX, mouseY, delta);
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(c, left, top, W, H);
        c.drawBorder(left + 34, top + 24, 80, 86, theme.accent);
        c.fill(left + 62, top + 187, left + 258, top + 188, theme.accent);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        if (client == null || client.player == null) return;

        AetheriumTheme theme = AetheriumTheme.current();
        c.drawCenteredTextWithShadow(textRenderer, "✦ MOCHILA · " + theme.label + " ✦",
                width / 2, top + 8, theme.accent);
        c.drawTextWithShadow(textRenderer, "Fabricación", left + 170, top + 27, theme.accent);
        c.drawTextWithShadow(textRenderer, "→", left + 218, top + 57, theme.accent);
        InventoryScreen.drawEntity(c, left + 35, top + 25, left + 113, top + 109,
                36, 0.0625F, mouseX, mouseY, client.player);

        int hovered = slotAt(mouseX, mouseY);
        for (int i = 0; i <= 45; i++) {
            int[] p = position(i);
            box(c, p[0], p[1], i == hovered ? 0xFFFFFFFF : theme.accent);
            ItemStack stack = client.player.playerScreenHandler.getSlot(i).getStack();
            c.drawItem(stack, p[0] + 2, p[1] + 2);
            c.drawStackOverlay(textRenderer, stack, p[0] + 2, p[1] + 2);
        }

        // Anillo y bolsa: bloqueados hasta que el plugin pueda guardarlos.
        box(c, left + 118, top + 46, 0xFFA678E8);
        box(c, left + 118, top + 68, 0xFFA678E8);
        c.drawTextWithShadow(textRenderer, "○", left + 125, top + 52, 0xFFA678E8);
        c.drawTextWithShadow(textRenderer, "▣", left + 125, top + 74, 0xFFA678E8);

        ItemStack cursor = client.player.playerScreenHandler.getCursorStack();
        if (!cursor.isEmpty()) {
            c.getMatrices().push();
            c.getMatrices().translate(0, 0, 300);
            c.drawItem(cursor, mouseX - 8, mouseY - 8);
            c.drawStackOverlay(textRenderer, cursor, mouseX - 8, mouseY - 8);
            c.getMatrices().pop();
        } else if (hovered >= 0) {
            ItemStack stack = client.player.playerScreenHandler.getSlot(hovered).getStack();
            if (!stack.isEmpty()) c.drawItemTooltip(textRenderer, stack, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        if (button > 1) return false;
        int slot = slotAt(x, y);
        if (slot >= 0) {
            click(slot, button, hasShiftDown() ? SlotActionType.QUICK_MOVE : SlotActionType.PICKUP);
        } else if (x < left || x >= left + W || y < top || y >= top + H) {
            click(-999, button, SlotActionType.PICKUP);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (client != null && client.options.inventoryKey.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void close() {
        if (client != null && client.player != null) {
            client.player.closeHandledScreen();
        }
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
