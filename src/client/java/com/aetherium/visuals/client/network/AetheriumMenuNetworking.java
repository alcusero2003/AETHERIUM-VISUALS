package com.aetherium.visuals.client.network;

import com.aetherium.visuals.client.menu.AetheriumInventoryScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.inventory.Inventory;

/** Opens the same AETHERIUM screen from Paper's /aetherium message or the E key. */
public final class AetheriumMenuNetworking {
    private AetheriumMenuNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(OpenMenuPayload.ID, OpenMenuPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(OpenMenuPayload.ID, (payload, context) ->
                context.client().execute(() ->
                        context.client().setScreen(new AetheriumInventoryScreen())));

        // Run before vanilla's input processing so E is consumed by AETHERIUM first.
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) {
                return;
            }

            if (client.player.isCreative() || client.player.isSpectator()) {
                return;
            }

            // Preserve the normal interaction while riding an entity with its own inventory.
            if (client.player.hasVehicle() && client.player.getVehicle() instanceof Inventory) {
                return;
            }

            if (client.options.inventoryKey.wasPressed()) {
                client.setScreen(new AetheriumInventoryScreen());
            }
        });
    }
}
