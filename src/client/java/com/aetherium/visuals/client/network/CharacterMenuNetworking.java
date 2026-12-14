package com.aetherium.visuals.client.network;

import com.aetherium.visuals.client.menu.CharacterMenuState;
import com.aetherium.visuals.client.menu.AetheriumCharacterScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class CharacterMenuNetworking {
    private CharacterMenuNetworking() {}
    public static void register() {
        PayloadTypeRegistry.playC2S().register(CharacterRequestPayload.ID, CharacterRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CharacterSelectPayload.ID, CharacterSelectPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CharacterProfilePayload.ID, CharacterProfilePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CharacterRacesPayload.ID, CharacterRacesPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CharacterClassesPayload.ID, CharacterClassesPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(CharacterProfilePayload.ID, (p,c) -> c.client().execute(() -> { CharacterMenuState.updateProfile(p.json()); refresh(c.client()); }));
        ClientPlayNetworking.registerGlobalReceiver(CharacterRacesPayload.ID, (p,c) -> c.client().execute(() -> { CharacterMenuState.updateCatalog(p.json(), true); refresh(c.client()); }));
        ClientPlayNetworking.registerGlobalReceiver(CharacterClassesPayload.ID, (p,c) -> c.client().execute(() -> { CharacterMenuState.updateCatalog(p.json(), false); refresh(c.client()); }));
    }
    private static void refresh(net.minecraft.client.MinecraftClient client) { if (client.currentScreen instanceof AetheriumCharacterScreen s) s.refreshFromServer(); }
    public static boolean requestProfile() {
        CharacterMenuState.profileReceived = false;
        if (!ClientPlayNetworking.canSend(CharacterRequestPayload.ID)) return false;
        ClientPlayNetworking.send(new CharacterRequestPayload("profile"));
        return true;
    }
    public static void select(String kind,String id) { if (ClientPlayNetworking.canSend(CharacterSelectPayload.ID)) ClientPlayNetworking.send(new CharacterSelectPayload(kind+":"+id)); }
}
