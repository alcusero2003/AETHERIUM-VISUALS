package com.aetherium.visuals.client.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Physical dimensional field sent by the Paper Grietas plugin. */
public record RiftFieldPayload(double x, double y, double z, float radius, boolean active)
        implements CustomPayload {
    public static final Id<RiftFieldPayload> ID =
            new Id<>(Identifier.of("aetherium", "rift_field"));

    public static final PacketCodec<RegistryByteBuf, RiftFieldPayload> CODEC =
            PacketCodec.of((value, buf) -> {
                buf.writeDouble(value.x());
                buf.writeDouble(value.y());
                buf.writeDouble(value.z());
                buf.writeFloat(value.radius());
                buf.writeBoolean(value.active());
            }, buf -> new RiftFieldPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readFloat(), buf.readBoolean()));

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
