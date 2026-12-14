package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CharacterProfilePayload(String json) implements CustomPayload {
    public static final Id<CharacterProfilePayload> ID = new Id<>(Identifier.of("aetherium", "character_profile"));
    public static final PacketCodec<RegistryByteBuf, CharacterProfilePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, CharacterProfilePayload::json, CharacterProfilePayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
