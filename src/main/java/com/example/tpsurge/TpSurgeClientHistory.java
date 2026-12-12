package com.example.tpsurge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TpSurgeClientHistory {
    private static List<TpSurgeHistory.Entry> entries = Collections.emptyList();
    static TpSurgeNetwork.Sync sync;
    private TpSurgeClientHistory() {}
    public static synchronized void set(List<TpSurgeHistory.Entry> value) {
        entries = Collections.unmodifiableList(new ArrayList<>(value));
    }
    public static synchronized List<TpSurgeHistory.Entry> get() { return entries; }
}
