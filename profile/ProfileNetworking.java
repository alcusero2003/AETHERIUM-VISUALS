package com.aetherium.visuals.client.profile;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Extended profile (pact, titles, rank, faction, guild, money) sent by the server, protocol v1. */
public final class ProfileNetworking {
    public record Title(String category, String text) {}

    public static String pactType = "", pactName = "", rank = "", faction = "", guild = "", clan = "", equipped = "";
    public static int favor = -1; // -1: the server did not report it
    public static double money;
    public static List<Title> titles = List.of();
    public static boolean received;

    private ProfileNetworking() {}

    private record Raw(Id<Raw> id, byte[] data) implements CustomPayload {
        @Override
        public Id<? extends CustomPayload> getId() {
            return id;
        }
    }

    private static final CustomPayload.Id<Raw> REPLY_ID = new CustomPayload.Id<>(Identifier.of("aetherium", "player_profile"));
    private static final CustomPayload.Id<Raw> REQUEST_ID = new CustomPayload.Id<>(Identifier.of("aetherium", "player_profile_request"));

    private static PacketCodec<RegistryByteBuf, Raw> codec(CustomPayload.Id<Raw> id) {
        return new PacketCodec<>() {
            @Override
            public Raw decode(RegistryByteBuf buf) {
                byte[] data = new byte[buf.readableBytes()];
                buf.readBytes(data);
                return new Raw(id, data);
            }

            @Override
            public void encode(RegistryByteBuf buf, Raw value) {
                buf.writeBytes(value.data());
            }
        };
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(REQUEST_ID, codec(REQUEST_ID));
        PayloadTypeRegistry.playS2C().register(REPLY_ID, codec(REPLY_ID));
        ClientPlayNetworking.registerGlobalReceiver(REPLY_ID, (payload, context) ->
                context.client().execute(() -> read(payload.data())));
    }

    /** Asks the server for fresh data; ignored when the plugin is not installed. */
    public static void request() {
        if (ClientPlayNetworking.canSend(REQUEST_ID)) ClientPlayNetworking.send(new Raw(REQUEST_ID, new byte[]{1}));
    }

    private static void read(byte[] data) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            int version = in.readUnsignedByte();
            if (version != 1 && version != 2) return; // unknown protocol
            pactType = in.readUTF();
            pactName = in.readUTF();
            rank = in.readUTF();
            faction = in.readUTF();
            guild = in.readUTF();
            money = in.readDouble();
            int count = in.readUnsignedByte();
            List<Title> read = new ArrayList<>();
            for (int i = 0; i < count; i++) read.add(new Title(in.readUTF(), in.readUTF()));
            titles = List.copyOf(read);
            if (version >= 2) {
                clan = in.readUTF();
                equipped = in.readUTF();
                favor = in.readShort();
            }
            received = true;
        } catch (IOException ignored) {
            // A damaged message is dropped; the last good data stays.
        }
    }

    public static String pactLabel() {
        return switch (pactType) {
            case "DEIDAD" -> "Pacto con";
            case "DEMONIO" -> "Deuda con";
            case "OLVIDADO" -> "Dios olvidado";
            case "CONSTELACION" -> "Constelación";
            case "ESPIRITU" -> "Espíritu";
            case "BESTIA_MITICA" -> "Bestia mítica";
            case "BESTIA_LEGENDARIA" -> "Bestia legendaria";
            default -> "";
        };
    }

    public static int pactColor() {
        return switch (pactType) {
            case "DEIDAD" -> 0xFFFFE08A;
            case "DEMONIO" -> 0xFFFF5D6C;
            case "OLVIDADO" -> 0xFF9BBFA8;
            case "CONSTELACION" -> 0xFF7FC4FF;
            case "ESPIRITU" -> 0xFF8DF5E4;
            default -> 0xFF9BE27A;
        };
    }

    public static String titleIcon(String category) {
        return switch (category) {
            case "NOBLE" -> "♛";
            case "MILITAR" -> "⚔";
            default -> "★";
        };
    }
}
