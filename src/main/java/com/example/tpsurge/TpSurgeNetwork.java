package com.example.tpsurge;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkEvent;

public final class TpSurgeNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(TpSurgeMod.MOD_ID, "main"),
        () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );
    private static int packetId = 0;

    private TpSurgeNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(RequestHistory.class, packetId++)
            .encoder((msg, buf) -> {})
            .decoder(buf -> new RequestHistory())
            .consumerMainThread((msg, ctx) -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new HistorySync(TpSurgeHistory.get(player)));
                }
                ctx.get().setPacketHandled(true);
            }).add();
        CHANNEL.messageBuilder(HistorySync.class, packetId++)
            .encoder(HistorySync::encode)
            .decoder(HistorySync::decode)
            .consumerMainThread((msg, ctx) -> {
                TpSurgeClientHistory.set(msg.entries);
                ctx.get().setPacketHandled(true);
            }).add();
    }

    public static void requestHistory() {
        CHANNEL.sendToServer(new RequestHistory());
    }

    public static final class RequestHistory {}

    public static final class HistorySync {
        final List<TpSurgeHistory.Entry> entries;
        HistorySync(List<TpSurgeHistory.Entry> entries) { this.entries = entries; }

        void encode(net.minecraft.network.FriendlyByteBuf buf) {
            buf.writeVarInt(entries.size());
            for (TpSurgeHistory.Entry entry : entries) {
                buf.writeUtf(entry.attackType);
                buf.writeVarInt(entry.tp);
                buf.writeUtf(entry.rarity);
                buf.writeBoolean(entry.success);
            }
        }

        static HistorySync decode(net.minecraft.network.FriendlyByteBuf buf) {
            int count = Math.min(buf.readVarInt(), TpSurgeHistory.LIMIT);
            java.util.ArrayList<TpSurgeHistory.Entry> entries = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                entries.add(new TpSurgeHistory.Entry(buf.readUtf(32), buf.readVarInt(), buf.readUtf(32), buf.readBoolean()));
            }
            return new HistorySync(entries);
        }
    }
}
