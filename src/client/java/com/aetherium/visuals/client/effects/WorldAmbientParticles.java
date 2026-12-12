package com.aetherium.visuals.client.effects;

import com.aetherium.visuals.client.world.WorldVisualState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;

/** Sparse ambient particles around the player; purely cosmetic and limited to AETHERIUM worlds. */
public final class WorldAmbientParticles {
    private static int tick;

    private WorldAmbientParticles() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            if (!WorldVisualState.isCelestial() && !WorldVisualState.isDraconic()) return;
            if (++tick % 8 != 0) return;

            Random random = client.world.random;
            double x = client.player.getX() + (random.nextDouble() - 0.5) * 12.0;
            double y = client.player.getY() + 0.5 + random.nextDouble() * 3.0;
            double z = client.player.getZ() + (random.nextDouble() - 0.5) * 12.0;

            if (WorldVisualState.isCelestial()) {
                client.world.addParticle(ParticleTypes.END_ROD, x, y, z,
                        (random.nextDouble() - 0.5) * 0.006, 0.006 + random.nextDouble() * 0.008,
                        (random.nextDouble() - 0.5) * 0.006);
            } else {
                client.world.addParticle(ParticleTypes.ASH, x, y, z,
                        (random.nextDouble() - 0.5) * 0.008, 0.002,
                        (random.nextDouble() - 0.5) * 0.008);
            }
        });
    }
}
