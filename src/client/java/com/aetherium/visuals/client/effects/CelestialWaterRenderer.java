package com.aetherium.visuals.client.effects;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

import java.awt.Color;
import com.aetherium.visuals.client.world.WorldVisualState;

/**
 * Lightweight animated rainbow tint for vanilla water.
 * The renderer reuses Minecraft's own water sprites and changes only vertex tint.
 */
public final class CelestialWaterRenderer {
    private static volatile boolean enabled = true;

    private CelestialWaterRenderer() {
    }

    public static void register() {
        SimpleFluidRenderHandler handler = new SimpleFluidRenderHandler(
                SimpleFluidRenderHandler.WATER_STILL,
                SimpleFluidRenderHandler.WATER_FLOWING,
                SimpleFluidRenderHandler.WATER_OVERLAY,
                0xFFFFFF
        ) {
            @Override
            public int getFluidColor(BlockRenderView view, BlockPos pos, FluidState state) {
                if (!enabled || !WorldVisualState.isCelestial() || pos == null) {
                    return 0xFFFFFF;
                }

                // Slow hue drift plus a subtle spatial gradient; no per-frame tasks or shaders.
                double time = System.nanoTime() / 8_000_000_000.0;
                double position = (pos.getX() * 0.0125 + pos.getZ() * 0.0125);
                float hue = (float) ((time + position) % 1.0);
                return Color.HSBtoRGB(hue, 0.62f, 1.0f) & 0xFFFFFF;
            }
        };

        FluidRenderHandlerRegistry.INSTANCE.register(
                net.minecraft.fluid.Fluids.WATER,
                net.minecraft.fluid.Fluids.FLOWING_WATER,
                handler
        );
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
