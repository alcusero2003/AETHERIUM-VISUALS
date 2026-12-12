package com.aetherium.visuals.client.network;

import com.aetherium.visuals.client.world.WorldVisualState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Receives the active world theme from AETHERIUM-WORLDS (Paper). */
public final class WorldThemeNetworking {
    private WorldThemeNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(WorldThemePayload.ID, WorldThemePayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(WorldThemePayload.ID,
                (payload, context) -> WorldVisualState.setTheme(payload.worldId()));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> WorldVisualState.reset());
    }
}
