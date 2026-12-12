package com.aetherium.visuals.client.effects;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

import java.awt.Color;
import com.aetherium.visuals.client.world.WorldVisualState;

/**
 * Animated ember tint for vanilla lava, reusing Minecraft's own lava sprites.
 * This is presentation-only; the Paper server remains authoritative.
 */
public final class DraconicLavaRenderer {
    private static volatile boolean enabled = true;

    private DraconicLavaRenderer() {
    }

    public static void register() {
        SimpleFluidRenderHandler handler = new SimpleFluidRenderHandler(
                SimpleFluidRenderHandler.LAVA_STILL,
                SimpleFluidRenderHandler.LAVA_FLOWING,
                SimpleFluidRenderHandler.LAVA_STILL,
                0xFFFFFF
        ) {
            @Override
            public int getFluidColor(BlockRenderView view, BlockPos pos, net.minecraft.fluid.FluidState state) {
                if (!enabled || !WorldVisualState.isDraconic() || pos == null) {
                    return 0xFFFFFF;
                }

                // Restrict the palette to molten crimson, ember orange and antique gold.
                double time = System.nanoTime() / 10_000_000_000.0;
                double spatial = (pos.getX() * 0.009 + pos.getZ() * 0.009);
                float hue = (float) (0.015 + 0.075 * (0.5 + 0.5 * Math.sin((time + spatial) * Math.PI * 2.0)));
                return Color.HSBtoRGB(hue, 0.82f, 1.0f) & 0xFFFFFF;
            }
        };

        FluidRenderHandlerRegistry.INSTANCE.register(Fluids.LAVA, Fluids.FLOWING_LAVA, handler);
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
