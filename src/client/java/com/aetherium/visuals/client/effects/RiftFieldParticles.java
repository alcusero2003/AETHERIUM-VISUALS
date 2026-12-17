package com.aetherium.visuals.client.effects;

import com.aetherium.visuals.client.world.RiftFieldVisualState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.particle.ParticleTypes;

/** Sparse, low-cost particle ring around active dimensional fields. */
public final class RiftFieldParticles {
    private static int tick;
    private RiftFieldParticles() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null || ++tick % 4 != 0) return;
            int rendered = 0;
            for (var field : RiftFieldVisualState.fields()) {
                if (rendered++ >= 8) break;
                double dx = client.player.getX() - field.x();
                double dy = client.player.getY() - field.y();
                double dz = client.player.getZ() - field.z();
                if (dx * dx + dy * dy + dz * dz > 48.0 * 48.0) continue;

                double phase = (tick * 0.11) % (Math.PI * 2.0);
                double radius = field.radius();
                for (int i = 0; i < 3; i++) {
                    double angle = phase + i * (Math.PI * 2.0 / 3.0);
                    double px = field.x() + Math.cos(angle) * radius;
                    double py = field.y() + 0.9 + Math.sin(angle) * 1.35;
                    double pz = field.z();
                    client.world.addParticle(ParticleTypes.PORTAL, px, py, pz,
                            -Math.cos(angle) * 0.012, 0.008, 0.006);
                }
                client.world.addParticle(ParticleTypes.END_ROD,
                        field.x(), field.y() + 0.9, field.z(), 0.0, 0.012, 0.0);
            }
        });
    }
}
