package com.example.tpsurge;

import net.minecraftforge.fml.common.Mod;

@Mod(TpSurgeMod.MOD_ID)
public final class TpSurgeMod {
    public static final String MOD_ID = "tpsurge";

    public TpSurgeMod() {
        TpSurgeNetwork.register();
    }
}
