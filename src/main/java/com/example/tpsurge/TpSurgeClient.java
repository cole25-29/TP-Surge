package com.example.tpsurge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = TpSurgeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TpSurgeClient {
    public static final KeyMapping HISTORY_KEY = new KeyMapping(
        "key.tpsurge.history", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_PERIOD, "key.categories.tpsurge"
    );

    private TpSurgeClient() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(HISTORY_KEY);
    }

    @Mod.EventBusSubscriber(modid = TpSurgeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ClientForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            if (HISTORY_KEY.isDown()) {
                if (!(mc.screen instanceof TpSurgeHistoryScreen)) {
                    TpSurgeNetwork.requestHistory();
                    mc.setScreen(new TpSurgeHistoryScreen());
                }
            } else if (mc.screen instanceof TpSurgeHistoryScreen) {
                mc.setScreen(null);
            }
        }
    }
}
