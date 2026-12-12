package com.aetherium.visuals.client.effects;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.NoteBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import com.aetherium.visuals.client.world.WorldVisualState;

/**
 * Lightweight cosmetic accents for AETHERIUM decorative carrier blocks.
 * Samples a few nearby positions instead of scanning the whole area, keeping
 * the effect inexpensive on low-memory/older client PCs.
 */
public final class DecorativeBlockParticles {
    private static int tick;

    private DecorativeBlockParticles() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            if (!WorldVisualState.isCelestial() && !WorldVisualState.isDraconic()) return;
            if (++tick % 10 != 0) return;

            Random random = client.world.random;
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int i = 0; i < 10; i++) {
                int x = client.player.getBlockX() + random.nextInt(13) - 6;
                int y = client.player.getBlockY() + random.nextInt(7) - 3;
                int z = client.player.getBlockZ() + random.nextInt(13) - 6;
                pos.set(x, y, z);

                var state = client.world.getBlockState(pos);
                if (!state.isOf(Blocks.NOTE_BLOCK)) continue;
                int note = state.get(NoteBlock.NOTE);
                double px = x + 0.5;
                double py = y + 0.65;
                double pz = z + 0.5;

                switch (note) {
                    case 17 -> client.world.addParticle(ParticleTypes.ENCHANT,
                            px, py, pz, 0.0, 0.025, 0.0);
                    case 18 -> client.world.addParticle(ParticleTypes.WAX_ON,
                            px, py, pz, 0.0, 0.015, 0.0);
                    case 19 -> client.world.addParticle(ParticleTypes.END_ROD,
                            px, py + 0.15, pz, 0.0, 0.018, 0.0);
                    case 21 -> client.world.addParticle(ParticleTypes.ASH,
                            px, py, pz, 0.0, 0.008, 0.0);
                    case 22 -> client.world.addParticle(ParticleTypes.SMALL_FLAME,
                            px, py, pz, 0.0, 0.012, 0.0);
                    case 23 -> client.world.addParticle(ParticleTypes.FLAME,
                            px, py, pz, 0.0, 0.018, 0.0);
                    default -> { /* Solid masonry remains particle-free. */ }
                }
            }
        });
    }
}
