package com.aetherium.visuals.client.effects;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class DraconicLavaControls {
    private static KeyBinding toggleKey;

    private DraconicLavaControls() {
    }

    public static void register() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aetherium_visuals.toggle_draconic_lava",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KeyBinding.MISC_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                boolean enabled = !DraconicLavaRenderer.isEnabled();
                DraconicLavaRenderer.setEnabled(enabled);
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.translatable(enabled
                                    ? "message.aetherium_visuals.lava_enabled"
                                    : "message.aetherium_visuals.lava_disabled"),
                            true
                    );
                }
            }
        });
    }
}
