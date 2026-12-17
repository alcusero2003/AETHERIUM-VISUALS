package com.aetherium.visuals.client.market;

import java.util.function.Function;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Raw byte market protocol; version and field limits are validated by MarketNetworking. */
public final class MarketPayloads {
    private MarketPayloads() { }

    private static <T extends CustomPayload> PacketCodec<RegistryByteBuf, T> raw(
            Function<byte[], T> make, Function<T, byte[]> bytes) {
        return new PacketCodec<>() {
            @Override public T decode(RegistryByteBuf buf) {
                byte[] data = new byte[buf.readableBytes()];
                buf.readBytes(data);
                return make.apply(data);
            }
            @Override public void encode(RegistryByteBuf buf, T value) {
                buf.writeBytes(bytes.apply(value));
            }
        };
    }

    public record Buy(byte[] data) implements CustomPayload {
        public static final Id<Buy> ID = new Id<>(Identifier.of("aetherium", "market_buy"));
        public static final PacketCodec<RegistryByteBuf, Buy> CODEC = raw(Buy::new, Buy::data);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
    public record Catalog(byte[] data) implements CustomPayload {
        public static final Id<Catalog> ID = new Id<>(Identifier.of("aetherium", "market_catalog"));
        public static final PacketCodec<RegistryByteBuf, Catalog> CODEC = raw(Catalog::new, Catalog::data);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
    public record Result(byte[] data) implements CustomPayload {
        public static final Id<Result> ID = new Id<>(Identifier.of("aetherium", "market_result"));
        public static final PacketCodec<RegistryByteBuf, Result> CODEC = raw(Result::new, Result::data);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
}
