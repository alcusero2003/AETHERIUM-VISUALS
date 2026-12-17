package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.market.MarketClientState;
import com.aetherium.visuals.client.market.MarketNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Fabric catalog for NPC merchants. All prices and checkout decisions remain server-side. */
public final class MarketCatalogScreen extends Screen {
    private final Screen parent;
    private int page;

    public MarketCatalogScreen(Screen parent) {
        super(Text.literal("AETHERIUM · Mercado"));
        this.parent = parent;
    }

    public void refreshFromServer() {
        if (client != null) client.setScreen(new MarketCatalogScreen(parent));
    }

    @Override protected void init() {
        MarketClientState.Catalog catalog = MarketClientState.catalog();
        int total = catalog == null ? 0 : catalog.items().size();
        int pages = Math.max(1, (total + 5) / 6);
        page = Math.max(0, Math.min(page, pages - 1));
        int left = width / 2 - 170;
        int top = Math.max(52, height / 2 - 82);
        if (catalog != null) {
            int start = page * 6;
            int end = Math.min(total, start + 6);
            for (int index = start; index < end; index++) {
                MarketClientState.Item item = catalog.items().get(index);
                int row = index - start;
                int y = top + row * 25;
                int amount16 = (int)Math.min(16L, item.stock());
                addDrawableChild(ButtonWidget.builder(Text.literal("x1"), button ->
                        MarketNetworking.buy(catalog.shopId(), item.key(), 1))
                        .dimensions(left + 235, y, 42, 20).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("x" + amount16), button ->
                        MarketNetworking.buy(catalog.shopId(), item.key(), amount16))
                        .dimensions(left + 282, y, 48, 20).build());
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Anterior"), button -> {
            page = Math.max(0, page - 1); refreshFromServer();
        }).dimensions(width / 2 - 105, height - 34, 68, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Siguiente"), button -> {
            page++; refreshFromServer();
        }).dimensions(width / 2 - 30, height - 34, 72, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), button -> close())
                .dimensions(width / 2 + 50, height - 34, 68, 20).build());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(context, 0, 0, width, height);
        int panelWidth = Math.min(380, width - 20);
        int left = (width - panelWidth) / 2;
        int top = Math.max(36, height / 2 - 105);
        context.fill(left, top, left + panelWidth, top + 188, 0xE00E0C1E);
        context.drawBorder(left, top, panelWidth, 188, theme.accent);
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        MarketClientState.Catalog catalog = MarketClientState.catalog();
        int accent = AetheriumTheme.current().accent;
        context.drawCenteredTextWithShadow(textRenderer,
                catalog == null ? "MERCADO NPC" : catalog.merchantName(), width / 2, 24, accent);
        int left = width / 2 - 160;
        int top = Math.max(52, height / 2 - 82);
        if (catalog == null || catalog.items().isEmpty()) {
            context.drawTextWithShadow(textRenderer, "No hay artículos disponibles.", left, top + 8, 0xFFE8E1D0);
        } else {
            int start = page * 6;
            int end = Math.min(catalog.items().size(), start + 6);
            for (int index = start; index < end; index++) {
                MarketClientState.Item item = catalog.items().get(index);
                int y = top + (index - start) * 25 + 6;
                String line = item.key() + "  ·  " + item.unitPriceAc() + " AC  ·  stock " + item.stock();
                context.drawTextWithShadow(textRenderer, line, left, y, 0xFFE8E1D0);
            }
        }
        String status = MarketClientState.status();
        if (!status.isBlank()) context.drawCenteredTextWithShadow(textRenderer, status,
                width / 2, height - 52, MarketClientState.lastPurchaseSuccess() ? 0xFF80E0A0 : 0xFFFF8080);
        context.drawCenteredTextWithShadow(textRenderer,
                "Los precios, el saldo y el stock se validan en el servidor.", width / 2,
                Math.max(36, height / 2 + 92), 0xFFB9B1C9);
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
