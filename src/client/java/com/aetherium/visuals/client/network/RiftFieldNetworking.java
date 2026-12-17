package com.aetherium.visuals.client.network;

import com.aetherium.visuals.client.world.RiftFieldVisualState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Receives physical rift-field anchors sent by AETHERIUM-GRIETAS on Paper. */
public final class RiftFieldNetworking {
    private RiftFieldNetworking() { }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(RiftFieldPayload.ID, RiftFieldPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(RiftFieldPayload.ID, (payload, context) ->
                RiftFieldVisualState.update(payload.x(), payload.y(), payload.z(),
                        payload.radius(), payload.active()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                RiftFieldVisualState.clear());
    }
}
