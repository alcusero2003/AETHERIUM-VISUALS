package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server request to open the AETHERIUM menu (sent by /aetherium). */
public record OpenMenuPayload(byte version) implements CustomPayload {
    public static final Id<OpenMenuPayload> ID =
            new Id<>(Identifier.of("aetherium", "open_menu"));
    public static final PacketCodec<RegistryByteBuf, OpenMenuPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BYTE, OpenMenuPayload::version, OpenMenuPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}