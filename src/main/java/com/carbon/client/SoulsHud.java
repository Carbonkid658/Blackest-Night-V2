package com.carbon.client;

import com.carbon.blacklantern.Souls;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

public class SoulsHud {

    private static final int WIDTH = 2;
    private static final int HEIGHT = 16;
    private static final int BACKGROUND = 0x80000000;
    private static final int COLOR = 0xFFB8C4D0;

    public static void init() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("blackestnight", "souls"), SoulsHud::draw);
    }
    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || ! Souls.isBlackLantern(player)) return;

        int x = graphics.guiWidth() / 2 - 123;
        int y = graphics.guiHeight() - 19;

        int filled = Math.round(HEIGHT * Souls.get(player) / (float) Souls.MAX);

        graphics.fill(
                x, y, x + WIDTH, y + HEIGHT, BACKGROUND);

        graphics.fill(
                x, y + HEIGHT - filled, x + WIDTH, y + HEIGHT, COLOR);
    }
    private SoulsHud() {}
}
