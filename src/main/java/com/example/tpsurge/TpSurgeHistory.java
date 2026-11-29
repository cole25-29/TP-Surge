package com.example.tpsurge;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;

public final class TpSurgeHistory {
    public static final int LIMIT = 20;
    private static final Map<UUID, Deque<Entry>> HISTORY = new HashMap<>();

    private TpSurgeHistory() {}

    public static synchronized void add(ServerPlayer player, String attackType, int tp, String rarity, boolean success) {
        Deque<Entry> entries = HISTORY.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
        entries.addFirst(new Entry(attackType, tp, rarity, success));
        while (entries.size() > LIMIT) entries.removeLast();
    }

    public static synchronized List<Entry> get(ServerPlayer player) {
        Deque<Entry> entries = HISTORY.get(player.getUUID());
        return entries == null ? Collections.emptyList() : new ArrayList<>(entries);
    }

    public static final class Entry {
        public final String attackType;
        public final int tp;
        public final String rarity;
        public final boolean success;

        public Entry(String attackType, int tp, String rarity, boolean success) {
            this.attackType = attackType;
            this.tp = tp;
            this.rarity = rarity;
            this.success = success;
        }
    }
}
