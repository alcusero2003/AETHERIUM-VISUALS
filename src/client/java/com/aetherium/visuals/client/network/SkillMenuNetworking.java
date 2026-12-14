package com.aetherium.visuals.client.network;

import com.aetherium.visuals.client.menu.SkillMenuState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class SkillMenuNetworking {
    private SkillMenuNetworking() {}

    public static void register() {
        PayloadTypeRegistry.playS2C().register(SkillMenuPayload.ID, SkillMenuPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SkillActivationPayload.ID, SkillActivationPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(SkillMenuPayload.ID, (payload, context) ->
                context.client().execute(() -> SkillMenuState.update(payload.json())));
    }
}
