package com.aetherium.visuals.client.network;

import com.aetherium.visuals.client.menu.AetheriumInventoryScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Opens the same AETHERIUM screen from Paper's /aetherium message or the E key. */
public final class AetheriumMenuNetworking {
    private AetheriumMenuNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(OpenMenuPayload.ID, OpenMenuPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(OpenMenuPayload.ID, (payload, context) ->
                context.client().execute(() ->
                        context.client().setScreen(new AetheriumInventoryScreen())));

        // Consume the vanilla inventory key before vanilla input handling opens
        // the standard inventory, so E and /aetherium lead to one shared screen.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) {
                return;
            }

            if (client.options.inventoryKey.wasPressed()) {
                client.setScreen(new AetheriumInventoryScreen());
            }
        });
    }
}
