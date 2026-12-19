package com.aetherium.visuals.client.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read only access to the panel bounds of any container screen. */
@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("x") int aetherium$x();
    @Accessor("y") int aetherium$y();
    @Accessor("backgroundWidth") int aetherium$width();
    @Accessor("backgroundHeight") int aetherium$height();
}
