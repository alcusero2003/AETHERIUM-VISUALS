package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** One-byte theme packet compatible with Paper's outgoing plugin-message channel. */
public record WorldThemePayload(byte worldId) implements CustomPayload {
    public static final Id<WorldThemePayload> ID =
            new Id<>(Identifier.of("aetherium", "world_theme"));

    public static final PacketCodec<RegistryByteBuf, WorldThemePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BYTE, WorldThemePayload::worldId, WorldThemePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
