package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SkillActivationPayload(byte slot) implements CustomPayload {
    public static final Id<SkillActivationPayload> ID =
            new Id<>(Identifier.of("aetherium", "characters_skill"));
    public static final PacketCodec<RegistryByteBuf, SkillActivationPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BYTE, SkillActivationPayload::slot, SkillActivationPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
