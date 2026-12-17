package com.aetherium.visuals.client.market;

import com.aetherium.visuals.client.menu.MarketCatalogScreen;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;

/** Client transport for server-authoritative NPC market catalogs and purchases. */
public final class MarketNetworking {
    public static final int PROTOCOL = 1;
    private MarketNetworking() { }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(MarketPayloads.Buy.ID, MarketPayloads.Buy.CODEC);
        PayloadTypeRegistry.playS2C().register(MarketPayloads.Catalog.ID, MarketPayloads.Catalog.CODEC);
        PayloadTypeRegistry.playS2C().register(MarketPayloads.Result.ID, MarketPayloads.Result.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(MarketPayloads.Catalog.ID, (payload, context) ->
                context.client().execute(() -> {
                    readCatalog(payload.data());
                    if (context.client().currentScreen instanceof MarketCatalogScreen screen)
                        screen.refreshFromServer();
                    else if (MarketClientState.catalog() != null)
                        context.client().setScreen(new MarketCatalogScreen(context.client().currentScreen));
                }));
        ClientPlayNetworking.registerGlobalReceiver(MarketPayloads.Result.ID, (payload, context) ->
                context.client().execute(() -> {
                    readResult(payload.data());
                }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> MarketClientState.clear());
    }

    public static void buy(String shopId, String itemKey, long quantity) {
        if (!ClientPlayNetworking.canSend(MarketPayloads.Buy.ID)) {
            MarketClientState.setResult(false, "El servidor no admite el protocolo de mercados Fabric.");
            return;
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeByte(PROTOCOL);
            out.writeUTF(shopId);
            out.writeUTF(itemKey);
            out.writeLong(Math.max(1L, Math.min(16L, quantity)));
            out.flush();
            ClientPlayNetworking.send(new MarketPayloads.Buy(bytes.toByteArray()));
        } catch (IOException ignored) { }
    }

    private static void readCatalog(byte[] data) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            int version = in.readUnsignedByte();
            if (version != PROTOCOL) throw new IOException("Protocolo de mercado incompatible.");
            String shopId = in.readUTF();
            String merchant = in.readUTF();
            int count = in.readUnsignedByte();
            if (count > 54) throw new IOException("Catálogo demasiado grande.");
            List<MarketClientState.Item> items = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                String key = in.readUTF();
                long stock = in.readLong();
                long price = in.readLong();
                if (!key.matches("[A-Z0-9_]{1,64}") || stock < 0 || price < 0)
                    throw new IOException("Artículo de catálogo inválido.");
                items.add(new MarketClientState.Item(key, stock, price));
            }
            if (in.available() != 0) throw new IOException("Datos sobrantes en catálogo.");
            MarketClientState.setCatalog(new MarketClientState.Catalog(shopId, merchant, items));
        } catch (IOException ex) {
            MarketClientState.setResult(false, ex.getMessage());
        }
    }

    private static void readResult(byte[] data) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            if (in.readUnsignedByte() != PROTOCOL) throw new IOException("Protocolo de mercado incompatible.");
            boolean success = in.readBoolean();
            String message = in.readUTF();
            if (in.available() != 0) throw new IOException("Datos sobrantes en resultado.");
            MarketClientState.setResult(success, message);
        } catch (IOException ex) {
            MarketClientState.setResult(false, "Respuesta de mercado inválida.");
        }
    }
}
