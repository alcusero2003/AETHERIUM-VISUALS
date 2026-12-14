package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CharacterRacesPayload(String json) implements CustomPayload {
    public static final Id<CharacterRacesPayload> ID = new Id<>(Identifier.of("aetherium", "character_races"));
    public static final PacketCodec<RegistryByteBuf, CharacterRacesPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, CharacterRacesPayload::json, CharacterRacesPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
