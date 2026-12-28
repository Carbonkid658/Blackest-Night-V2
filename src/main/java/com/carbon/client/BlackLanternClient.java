package com.carbon.client;

import com.carbon.BlackestNightV2;
import com.carbon.blacklantern.BlackSouls;
import dev.amble.core.ringpowers.CorpsSynergy;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;

public class BlackLanternClient implements ClientModInitializer {
    private static final int SOUL_COLOR = 0xFF9FE8E0;
    private static final int WIDTH = 2;
    private static final int HEIGHT = 16;
    private static final int LEFT_OF_CENTER = 123;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, BlackestNightV2.id("soul_meter"),
                BlackLanternClient::extract);
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || !BlackSouls.wearsBlack(player)) return;
        int souls = BlackSouls.get(player);
        if (souls <= 0) return;

        int x = graphics.guiWidth() / 2 - LEFT_OF_CENTER + CorpsSynergy.get(player).influences().size();
        int y = graphics.guiHeight() - HEIGHT - 3;
        int filled = Math.max(1, Math.round(HEIGHT * souls / (float) BlackSouls.MAX));
        int color = souls < BlackSouls.MAX / 5 && (player.tickCount / 6) % 2 == 0 ? ARGB.color(110, SOUL_COLOR) : SOUL_COLOR;
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0x80000000);
        graphics.fill(x, y + HEIGHT - filled, x + WIDTH, y + HEIGHT, color);
    }
}

