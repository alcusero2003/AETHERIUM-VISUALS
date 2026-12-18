package com.aetherium.visuals.client.npc;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;

/** Client side of the NPC protocol v1. Everything shown here comes from the server. */
public final class NpcNetworking {
    public static final int VERSION = 1;
    public record Entry(UUID id, String name, String profession, String faction, String quality, String order,
                        String world, int x, int y, int z, int loyalty, boolean loaded, boolean military) {}
    public record Detail(UUID id, String name, String profession, String professionRank, String militaryRank,
                         String militaryRole, String quality, long qualityXp, String social, String faction,
                         String unit, double loyalty, boolean released, boolean combat, String order, String world,
                         int x, int y, int z, int route, long created, boolean loaded, String owner) {}

    public static List<Entry> entries = List.of();
    public static Detail detail;
    public static int page, pages = 1, total, listStatus = -1, detailStatus = -1;
    public static Runnable onChange = () -> {};

    private NpcNetworking() {}

    public static void register() {
        PayloadTypeRegistry.playC2S().register(NpcPayloads.Request.ID, NpcPayloads.Request.CODEC);
        PayloadTypeRegistry.playS2C().register(NpcPayloads.ListReply.ID, NpcPayloads.ListReply.CODEC);
        PayloadTypeRegistry.playS2C().register(NpcPayloads.DetailReply.ID, NpcPayloads.DetailReply.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(NpcPayloads.ListReply.ID, (payload, context) ->
                context.client().execute(() -> {
                    readList(payload.data());
                    onChange.run();
                }));
        ClientPlayNetworking.registerGlobalReceiver(NpcPayloads.DetailReply.ID, (payload, context) ->
                context.client().execute(() -> {
                    readDetail(payload.data());
                    onChange.run();
                }));
    }

    /** True when the server announced the channel, i.e. the NPC plugin is installed. */
    public static boolean serverSupports() {
        return MinecraftClient.getInstance().getNetworkHandler() != null
                && ClientPlayNetworking.canSend(NpcPayloads.Request.ID);
    }

    public static void requestList(int page, String query, int filter) {
        send(out -> {
            out.writeByte(1);
            out.writeShort(Math.max(0, page));
            out.writeUTF(query.length() > 32 ? query.substring(0, 32) : query);
            out.writeByte(filter);
        });
    }

    public static void requestDetail(UUID id) {
        detail = null;
        detailStatus = -1;
        send(out -> {
            out.writeByte(2);
            out.writeLong(id.getMostSignificantBits());
            out.writeLong(id.getLeastSignificantBits());
        });
    }

    private interface Body {
        void write(DataOutputStream out) throws IOException;
    }

    private static void send(Body body) {
        if (!serverSupports()) {
            listStatus = -2;
            onChange.run();
            return;
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeByte(VERSION);
            body.write(out);
            ClientPlayNetworking.send(new NpcPayloads.Request(bytes.toByteArray()));
        } catch (IOException ignored) {
            // A memory buffer does not fail.
        }
    }

    private static void readList(byte[] data) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            in.readUnsignedByte(); // version
            listStatus = in.readUnsignedByte();
            if (listStatus != 0) return;
            page = in.readUnsignedShort();
            pages = Math.max(1, in.readUnsignedShort());
            total = in.readUnsignedShort();
            int count = in.readUnsignedByte();
            List<Entry> read = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                read.add(new Entry(new UUID(in.readLong(), in.readLong()), in.readUTF(), in.readUTF(), in.readUTF(),
                        in.readUTF(), in.readUTF(), in.readUTF(), in.readInt(), in.readInt(), in.readInt(),
                        in.readUnsignedByte(), in.readBoolean(), in.readBoolean()));
            }
            entries = List.copyOf(read);
        } catch (IOException e) {
            listStatus = 2; // damaged message: treated as a bad reply
        }
    }

    private static void readDetail(byte[] data) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            in.readUnsignedByte();
            detailStatus = in.readUnsignedByte();
            if (detailStatus != 0) return;
            detail = new Detail(new UUID(in.readLong(), in.readLong()), in.readUTF(), in.readUTF(), in.readUTF(),
                    in.readUTF(), in.readUTF(), in.readUTF(), in.readLong(), in.readUTF(), in.readUTF(), in.readUTF(),
                    in.readDouble(), in.readBoolean(), in.readBoolean(), in.readUTF(), in.readUTF(), in.readInt(),
                    in.readInt(), in.readInt(), in.readUnsignedShort(), in.readLong(), in.readBoolean(), in.readUTF());
        } catch (IOException e) {
            detailStatus = 2;
        }
    }

    public static String statusText(int status) {
        return switch (status) {
            case -2 -> "El servidor no tiene el plugin AETHERIUM NPC LIFE (1.9.0 o superior).";
            case 0 -> "";
            case 1 -> "No tienes permiso (aetherium.npc.view).";
            case 3 -> "Ese personaje ya no existe.";
            case 4 -> "El mod y el plugin usan versiones distintas del protocolo.";
            case 5 -> "Demasiado rápido; espera un momento.";
            default -> "Solicitud rechazada por el servidor.";
        };
    }

    public static String pretty(String value) {
        if (value == null || value.isBlank()) return "—";
        String text = value.replace('_', ' ').toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
