package com.example.tpsurge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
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
        private static boolean wasHeld;
        private static int refreshTicks;

        private static boolean visible(Minecraft mc) {
            return mc.player != null && mc.level != null && mc.screen == null
                && mc.isWindowActive() && HISTORY_KEY.isDown();
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) {
                TpSurgeClientHistory.set(java.util.List.of());
            }
            boolean held = visible(mc);
            if (held && (!wasHeld || ++refreshTicks >= 10)) {
                TpSurgeNetwork.requestHistory();
                refreshTicks = 0;
            }
            if (!held) refreshTicks = 0;
            wasHeld = held;
        }

        @SubscribeEvent
        public static void onRenderGui(RenderGuiEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (visible(mc)) TpSurgeHistoryScreen.renderOverlay(event.getGuiGraphics(), mc);
        }
    }
}
