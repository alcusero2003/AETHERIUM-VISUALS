package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.network.OpenMenuPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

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

    private static Screen origin;

    public static boolean openServerScreen(MinecraftClient client, String section, Screen from) {
        if (client == null || client.player == null || section == null) return false;
        Screen next = switch (section) {
            case "Razas" -> new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.RACES);
            case "Clases" -> new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.CLASSES);
            case "Perfil" -> new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.PROFILE);
            case "Habilidades" -> new AetheriumSkillsScreen();
            case "Misiones", "Clanes", "Facciones", "Rangos", "Forja", "Bestiario",
                    "Monturas", "Comercio", "Mundo", "Dioses", "Ajustes" ->
                    new AetheriumSectionScreen(from, section);
            default -> null;
        };
        if (next == null) return false;
        origin = from;
        client.setScreen(next);
        return true;
    }

    public static void back(MinecraftClient client) {
        client.setScreen(origin != null ? origin : new AetheriumInventoryScreen());
    }
}
