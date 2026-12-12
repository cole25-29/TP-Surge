package com.example.tpsurge;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import com.dragonminez.common.stats.StatsData;

final class TpSurgeProgress {
    static CompoundTag data(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        CompoundTag d = persisted.getCompound("tpsurge2");
        persisted.put("tpsurge2", d);
        if (!d.contains("capacity")) { d.putInt("capacity",10); d.putInt("level",1); }
        long day = Math.floorDiv(p.getServer().overworld().getDayTime(), 24000L);
        if (!d.contains("day") || day > d.getLong("day")) {
            d.putLong("day",day); d.putInt("used",0);
        }
        return d;
    }
    static long cost(StatsData s, boolean level) {
        if (s == null) return -1;
        int c = s.getSingleStatCost(s.getStats().getTotalStats());
        return c <= 0 || c == Integer.MAX_VALUE ? -1 : (long)c * (level ? 100 : 10);
    }
    // DMZ resource API is resolved at runtime; fail closed if unsupported.
    static double balance(StatsData s) {
        if (s == null) return -1;
        try {
            Object r = s.getResources();
            return ((Number)r.getClass().getMethod("getTrainingPoints").invoke(r)).doubleValue();
        } catch (ReflectiveOperationException | ClassCastException e) { return -1; }
    }
    static String upgrade(ServerPlayer p, boolean level) {
        CompoundTag d = data(p);
        String key = level ? "level" : "capacity";
        if (d.getInt(key) == Integer.MAX_VALUE) return "Maximum integer limit reached";
        StatsData s = TpSurgeEvents.getStats(p);
        long cost = cost(s,level);
        double before = balance(s);
        if (cost < 0 || !Double.isFinite(before) || before < 0) return "TP API unavailable";
        if (before < cost) return "Not enough TP";
        try {
            Object r = s.getResources();
            java.lang.reflect.Method setter = r.getClass().getMethod("setTrainingPoints", double.class);
            setter.invoke(r, before - cost);
            if (balance(s) != before - cost) {
                setter.invoke(r,before);
                return "TP deduction could not be verified";
            }
        } catch (ReflectiveOperationException e) { return "DMZ TP setter unavailable"; }
        d.putInt(key,d.getInt(key)+1);
        return "Upgrade purchased";
    }
}
