package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CharacterSelectPayload(String value) implements CustomPayload {
    public static final Id<CharacterSelectPayload> ID = new Id<>(Identifier.of("aetherium", "character_select"));
    public static final PacketCodec<RegistryByteBuf, CharacterSelectPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, CharacterSelectPayload::value, CharacterSelectPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}