package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CharacterRequestPayload(String value) implements CustomPayload {
    public static final Id<CharacterRequestPayload> ID = new Id<>(Identifier.of("aetherium", "character_request"));
    public static final PacketCodec<RegistryByteBuf, CharacterRequestPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, CharacterRequestPayload::value, CharacterRequestPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}