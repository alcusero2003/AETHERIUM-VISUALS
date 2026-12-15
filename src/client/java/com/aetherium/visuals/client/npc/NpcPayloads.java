package com.aetherium.visuals.client.npc;

import java.util.function.Function;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Raw byte payloads; the format is defined by the plugin protocol (version 1). */
public final class NpcPayloads {
    private NpcPayloads() {}

    private static <T extends CustomPayload> PacketCodec<RegistryByteBuf, T> raw(
            Function<byte[], T> make, Function<T, byte[]> bytes) {
        return new PacketCodec<>() {
            @Override
            public T decode(RegistryByteBuf buf) {
                byte[] data = new byte[buf.readableBytes()];
                buf.readBytes(data);
                return make.apply(data);
            }

            @Override
            public void encode(RegistryByteBuf buf, T value) {
                buf.writeBytes(bytes.apply(value));
            }
        };
    }

    public record Request(byte[] data) implements CustomPayload {
        public static final Id<Request> ID = new Id<>(Identifier.of("aetherium", "npc_request"));
        public static final PacketCodec<RegistryByteBuf, Request> CODEC = raw(Request::new, Request::data);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record ListReply(byte[] data) implements CustomPayload {
        public static final Id<ListReply> ID = new Id<>(Identifier.of("aetherium", "npc_list"));
        public static final PacketCodec<RegistryByteBuf, ListReply> CODEC = raw(ListReply::new, ListReply::data);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record DetailReply(byte[] data) implements CustomPayload {
        public static final Id<DetailReply> ID = new Id<>(Identifier.of("aetherium", "npc_detail"));
        public static final PacketCodec<RegistryByteBuf, DetailReply> CODEC = raw(DetailReply::new, DetailReply::data);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}
