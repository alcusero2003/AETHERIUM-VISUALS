package com.aetherium.visuals.client.input;

import com.aetherium.visuals.client.menu.SkillMenuState;
import com.aetherium.visuals.client.network.SkillActivationPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.text.Text;

public final class SkillHotkeyController {
    private static boolean waitingForSlot;
    private static int ticksRemaining;

    private SkillHotkeyController() {}

    public static void register() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) {
                waitingForSlot = false;
                ticksRemaining = 0;
                return;
            }

            boolean hasEquipped = SkillMenuState.slots.values().stream().anyMatch(id -> id != null && !id.isBlank());
            if (!waitingForSlot && hasEquipped && client.options.attackKey.wasPressed()) {
                // Consume the left-click press: it arms the skill selector instead of performing a basic attack.
                waitingForSlot = true;
                ticksRemaining = 40;
                client.inGameHud.setOverlayMessage(Text.literal("AETHERIUM • Elige una habilidad: 1–9"), false);
            }

            if (!waitingForSlot) return;

            int selected = -1;
            for (int i = 0; i < client.options.hotbarKeys.length; i++) {
                if (client.options.hotbarKeys[i].wasPressed() && selected == -1) selected = i + 1;
            }

            if (selected != -1) {
                ClientPlayNetworking.send(new SkillActivationPayload((byte) selected));
                client.inGameHud.setOverlayMessage(Text.literal("Habilidad " + selected + " activada"), false);
                waitingForSlot = false;
                ticksRemaining = 0;
                return;
            }

            if (--ticksRemaining <= 0) {
                waitingForSlot = false;
                client.inGameHud.setOverlayMessage(Text.literal("Selección de habilidad cancelada"), false);
            }
        });
    }
}
