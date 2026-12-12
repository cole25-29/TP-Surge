package com.example.tpsurge;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class TpSurgeNetwork {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(TpSurgeMod.MOD_ID,"main"), () -> "2", "2"::equals, "2"::equals);
    record Request(int action) {}
    record Sync(int used,int capacity,int level,long capacityCost,long levelCost,double balance,String message,List<TpSurgeHistory.Entry> entries) {
        void encode(FriendlyByteBuf b) {
            b.writeVarInt(used); b.writeVarInt(capacity); b.writeVarInt(level); b.writeLong(capacityCost); b.writeLong(levelCost); b.writeDouble(balance); b.writeUtf(message);
            b.writeVarInt(entries.size());
            for (var e:entries) { b.writeUtf(e.attackType); b.writeVarInt(e.tp); b.writeUtf(e.rarity); b.writeBoolean(e.success); }
        }
        static Sync decode(FriendlyByteBuf b) {
            int u=b.readVarInt(), c=b.readVarInt(), l=b.readVarInt(); long cc=b.readLong(), lc=b.readLong(); double bal=b.readDouble(); String m=b.readUtf();
            int count=b.readVarInt(); if(count<0 || count>TpSurgeHistory.LIMIT) throw new IllegalArgumentException("Invalid history size");
            var entries=new ArrayList<TpSurgeHistory.Entry>();
            for(int i=0;i<count;i++) entries.add(new TpSurgeHistory.Entry(b.readUtf(32),b.readVarInt(),b.readUtf(32),b.readBoolean()));
            return new Sync(u,c,l,cc,lc,bal,m,entries);
        }
    }
    static void send(ServerPlayer p,String message) {
        var d=TpSurgeProgress.data(p); var s=TpSurgeEvents.getStats(p);
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Sync(d.getInt("used"),d.getInt("capacity"),d.getInt("level"),TpSurgeProgress.cost(s,false),TpSurgeProgress.cost(s,true),TpSurgeProgress.balance(s),message,TpSurgeHistory.get(p)));
    }
    public static void register() {
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((m,b)->b.writeVarInt(m.action())).decoder(b->new Request(b.readVarInt())).consumerMainThread((m,ctx)->{
            ServerPlayer p=ctx.get().getSender();
            if(p!=null && m.action()>=0 && m.action()<=2) send(p,m.action()==0?"":TpSurgeProgress.upgrade(p,m.action()==2));
            ctx.get().setPacketHandled(true);
        }).add();
        CHANNEL.messageBuilder(Sync.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder(Sync::encode).decoder(Sync::decode).consumerMainThread((m,ctx)->{
            TpSurgeClientHistory.sync=m; ctx.get().setPacketHandled(true);
        }).add();
    }
    public static void requestHistory(){ CHANNEL.sendToServer(new Request(0)); }
    static void upgrade(boolean level){ CHANNEL.sendToServer(new Request(level?2:1)); }
}
