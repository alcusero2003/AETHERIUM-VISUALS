package com.aetherium.visuals.client.hud;

import com.aetherium.visuals.client.menu.CharacterMenuState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Toasts for level ups, new race or class and nearly broken equipment. */
public final class AetheriumNotifications {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD,
            EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final boolean[] warned = new boolean[SLOTS.length];
    private static int ticks, level;
    private static String race, className;

    private AetheriumNotifications() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AetheriumNotifications::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null) {
            ticks = 0;
            return;
        }
        // The first seconds after joining only record values, so nothing fires by mistake.
        boolean ready = ++ticks > 100 && AetheriumHud.notifications;
        if (ready && client.player.experienceLevel > level) {
            show(client, "¡Subiste de nivel!", "Nivel " + client.player.experienceLevel);
        }
        level = client.player.experienceLevel;
        if (ready && changed(race, CharacterMenuState.raceName)) {
            show(client, "Raza actualizada", CharacterMenuState.raceName);
        }
        race = CharacterMenuState.raceName;
        if (ready && changed(className, CharacterMenuState.className)) {
            show(client, "Clase actualizada", CharacterMenuState.className);
        }
        className = CharacterMenuState.className;

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = client.player.getEquippedStack(SLOTS[i]);
            boolean low = stack.isDamageable()
                    && (stack.getMaxDamage() - stack.getDamage()) * 10 < stack.getMaxDamage();
            if (low && !warned[i] && ready) {
                show(client, "Equipo a punto de romperse", stack.getName().getString());
            }
            warned[i] = low;
        }
    }

    // Only a real change between two chosen values counts, not the first data from the server.
    private static boolean changed(String before, String now) {
        return before != null && now != null && !now.isBlank()
                && !before.equals(now) && !before.equals("Sin elegir");
    }

    private static void show(MinecraftClient client, String title, String detail) {
        SystemToast.add(client.getToastManager(), SystemToast.Type.PERIODIC_NOTIFICATION,
                Text.literal(title), Text.literal(detail));
    }
}
