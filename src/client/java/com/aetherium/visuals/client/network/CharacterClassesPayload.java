package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CharacterClassesPayload(String json) implements CustomPayload {
    public static final Id<CharacterClassesPayload> ID = new Id<>(Identifier.of("aetherium", "character_classes"));
    public static final PacketCodec<RegistryByteBuf, CharacterClassesPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, CharacterClassesPayload::json, CharacterClassesPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
