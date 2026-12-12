package com.aetherium.visuals.client.effects;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CelestialWaterControls {
    private static KeyBinding toggleKey;

    private CelestialWaterControls() {
    }

    public static void register() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aetherium_visuals.toggle_celestial_water",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                boolean enabled = !CelestialWaterRenderer.isEnabled();
                CelestialWaterRenderer.setEnabled(enabled);
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.translatable(enabled
                                    ? "message.aetherium_visuals.water_enabled"
                                    : "message.aetherium_visuals.water_disabled"),
                            true
                    );
                }
            }
        });
    }
}
