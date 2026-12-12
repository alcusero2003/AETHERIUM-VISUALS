package com.aetherium.visuals.client;

import com.aetherium.visuals.client.effects.CelestialWaterControls;
import com.aetherium.visuals.client.effects.CelestialWaterRenderer;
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
        LOGGER.info("AETHERIUM VISUALS 0.1.0 initialized for Minecraft 1.21.4");
    }
}
