package com.example.tpsurge;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TpSurgeHistoryScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 250;

    public TpSurgeHistoryScreen() {
        super(Component.literal("TP Surge — Punch History"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        g.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8101018);
        g.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF777777);
        g.drawCenteredString(this.font, "TP SURGE — PUNCH HISTORY", this.width / 2, top + 10, 0xFFFFFF);
        g.drawString(this.font, "Latest 20 reward attempts", left + 12, top + 27, 0xFFAAAAAA, false);

        List<TpSurgeHistory.Entry> entries = TpSurgeClientHistory.get();
        int y = top + 47;
        if (entries.isEmpty()) {
            g.drawCenteredString(this.font, "No TP reward attempts recorded yet.", this.width / 2, y + 20, 0xFFBBBBBB);
        } else {
            int index = 1;
            for (TpSurgeHistory.Entry entry : entries) {
                int attackColor = switch (entry.attackType) {
                    case "MELEE" -> 0xFFCCCCCC;
                    case "KI" -> 0xFF55AAFF;
                    case "STRIKE" -> 0xFFFF5555;
                    default -> 0xFFFFFFFF;
                };
                int rarityColor = rarityColor(entry.rarity);
                String attack = entry.attackType;
                String rarity = entry.success ? entry.rarity : "FAILED";
                g.drawString(this.font, "#" + index, left + 12, y, 0xFF888888, false);
                g.drawString(this.font, attack, left + 42, y, attackColor, false);
                g.drawString(this.font, rarity, left + 112, y, entry.success ? rarityColor : 0xFFFF6666, false);
                String amount = entry.success ? "+" + String.format("%,d", entry.tp) + " TP" : "0 TP";
                g.drawString(this.font, amount, left + PANEL_WIDTH - 12 - this.font.width(amount), y, entry.success ? 0xFFFFFFFF : 0xFFFF7777, false);
                y += 9;
                index++;
                if (y > top + PANEL_HEIGHT - 12) break;
            }
        }
        g.drawCenteredString(this.font, "Release [.] to close", this.width / 2, top + PANEL_HEIGHT - 14, 0xFF999999);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private static int rarityColor(String rarity) {
        return switch (rarity) {
            case "COMMON" -> 0xFFAAAAAA;
            case "UNCOMMON" -> 0xFF55CC66;
            case "RARE" -> 0xFF5599FF;
            case "EPIC" -> 0xFFBB66EE;
            case "LEGENDARY" -> 0xFFFFCC33;
            case "MYTHIC" -> 0xFFFF5555;
            case "TRANSCENDENT" -> 0xFFFF8844;
            default -> 0xFFFFFFFF;
        };
    }

    @Override public boolean isPauseScreen() { return false; }
}
