package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.network.OpenMenuPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;

/** Single entry point for both the inventory key and /aetherium. */
public final class AetheriumMenu {
    private AetheriumMenu() {}

    public static void register() {
        PayloadTypeRegistry.playS2C().register(OpenMenuPayload.ID, OpenMenuPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(OpenMenuPayload.ID,
                (payload, context) -> context.client().execute(() -> open(context.client())));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.interactionManager == null || client.currentScreen != null) return;
            if (client.player.isCreative() || client.player.isSpectator()
                    || client.interactionManager.hasRidingInventory()) return;
            while (client.options.inventoryKey.wasPressed()) {
                open(client);
            }
        });
    }

    public static void open(MinecraftClient client) {
        if (client.player != null) client.setScreen(new AetheriumHubScreen());
    }
}