package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SkillMenuPayload(String json) implements CustomPayload {
    public static final Id<SkillMenuPayload> ID =
            new Id<>(Identifier.of("aetherium", "characters_menu"));
    public static final PacketCodec<RegistryByteBuf, SkillMenuPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, SkillMenuPayload::json, SkillMenuPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
