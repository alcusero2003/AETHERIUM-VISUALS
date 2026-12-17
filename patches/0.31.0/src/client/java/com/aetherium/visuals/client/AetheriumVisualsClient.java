package com.aetherium.visuals.client;

import com.aetherium.visuals.client.effects.CelestialWaterControls;
import com.aetherium.visuals.client.effects.CelestialWaterRenderer;
import com.aetherium.visuals.client.effects.DraconicLavaControls;
import com.aetherium.visuals.client.effects.DraconicLavaRenderer;
import com.aetherium.visuals.client.effects.WorldAmbientParticles;
import com.aetherium.visuals.client.effects.DecorativeBlockParticles;
import com.aetherium.visuals.client.hud.AetheriumHud;
import com.aetherium.visuals.client.npc.NpcListScreen;
import com.aetherium.visuals.client.npc.NpcNetworking;
import com.aetherium.visuals.client.menu.AetheriumSections;
import com.aetherium.visuals.client.profile.ProfileNetworking;
import com.aetherium.visuals.client.divinity.DivinityChatScreen;
import com.aetherium.visuals.client.civilization.CivilizationScreen;
import net.minecraft.client.MinecraftClient;
import com.aetherium.visuals.client.hud.AetheriumNotifications;
import com.aetherium.visuals.client.menu.AetheriumArt;
import com.aetherium.visuals.client.menu.AetheriumCompare;
import com.aetherium.visuals.client.menu.AetheriumContainerSkin;
import com.aetherium.visuals.client.menu.AetheriumPortraits;
import com.aetherium.visuals.client.menu.AetheriumMenu;
import com.aetherium.visuals.client.input.SkillHotkeyController;
import com.aetherium.visuals.client.network.SkillMenuNetworking;
import com.aetherium.visuals.client.network.CharacterMenuNetworking;
import com.aetherium.visuals.client.network.WorldThemeNetworking;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry point; gameplay authority remains on the Paper server. */
public final class AetheriumVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherium_visuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        CelestialWaterRenderer.register();
        CelestialWaterControls.register();
        DraconicLavaRenderer.register();
        DraconicLavaControls.register();
        WorldThemeNetworking.register();
        WorldAmbientParticles.register();
        DecorativeBlockParticles.register();
        SkillMenuNetworking.register();
        SkillHotkeyController.register();
        CharacterMenuNetworking.register();
        AetheriumMenu.register();
        AetheriumArt.register();
        AetheriumHud.register();
        NpcNetworking.register();
        ProfileNetworking.register();
        AetheriumSections.register("NPC", "Personajes y aldeanos del mundo", "razas", () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.setScreen(new NpcListScreen(client.currentScreen));
        });
        AetheriumSections.register("Divinidades", "Comunicaciones públicas y notificaciones de entidades", "dioses", () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.setScreen(new DivinityChatScreen(client.currentScreen));
        });
        AetheriumSections.register("Civilizaciones", "Pueblos, reinos y relaciones interdimensionales", "mundo", () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.setScreen(new CivilizationScreen(client.currentScreen));
        });
        AetheriumNotifications.register();
        AetheriumCompare.register();
        AetheriumPortraits.register();
        AetheriumContainerSkin.register();
        com.aetherium.visuals.client.menu.AetheriumStationScreen.register();
        LOGGER.info("AETHERIUM VISUALS 0.31.0 initialized for Minecraft 1.21.4");
    }
}
