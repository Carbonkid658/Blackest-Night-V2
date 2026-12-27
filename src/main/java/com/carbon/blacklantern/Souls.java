package com.carbon.blacklantern;

import com.mojang.serialization.Codec;
import dev.amble.core.BrightestDayAttachments;
import dev.amble.core.items.PowerRingItem;
import dev.amble.core.ringpowers.LanternCorps;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;

public class Souls {
    public static final int MAX = 100;
    private static final int SOULS_PER_KILL = 5;
    private static final int CHARGE_PER_KILL = 250;
    private static final int EMPOWERED_ABOVE = 75;
    private static final float MAX_DAMAGE_BONUS = 0.35f;

    public static final AttachmentType<Integer> SOULS = AttachmentRegistry.<Integer>builder()
            .initializer(() -> 0)
            .persistent(Codec.INT)
            .copyOnDeath()
            .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
            .buildAndRegister(Identifier.fromNamespaceAndPath("blackestnight", "souls"));

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> onKill(victim));
        ServerTickEvents.END_SERVER_TICK.register(Souls::tick);
    }

    public static int get(Player player) {
        return player.getAttachedOrElse(SOULS, 0);
    }

    public static void add(ServerPlayer player, int amount) {
        player.setAttached(SOULS,Math.clamp(get(player) + amount, 0, MAX));
    }

    public static boolean isBlackLantern(Player player) {
        return PowerRingItem.getWornCorps(player).orElse(null) == LanternCorps.BLACK;
    }

    private static void onKill(LivingEntity victim) {
        if (! (
                victim.getKillCredit() instanceof ServerPlayer killer
                ) || killer == victim) return;
        if (! isBlackLantern(killer)) return;
        add(killer, SOULS_PER_KILL);

        ItemStack ring = PowerRingItem.getWornRing(killer);
        PowerRingItem.chargeRing(ring, CHARGE_PER_KILL);
        if (ring == BrightestDayAttachments.getRing(killer)) {
            BrightestDayAttachments.setRing(killer, ring);
        }
    }

    public static boolean isEmpowered(Player player) {
        return get(player) > EMPOWERED_ABOVE && isBlackLantern(player) && PowerRingItem.hasCharge(player);
    }

    public static float damageMultiplier(Player player) {
        float souls = get(player) / (float) MAX;
        return 1.0F + MAX_DAMAGE_BONUS * souls / (1.0F + souls);
    }

    private static void tick(MinecraftServer server) {
      int time = server.getTickCount();
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
          if (time % 8 == 0 && !player.isSpectator() && isEmpowered(player)) {
              player.level().sendParticles(ParticleTypes.SOUL, player.getX(),
                      player.getY() + 1.0, player.getZ(), 2, 0.3, 0.5, 0.3, 0.01);

      }
    }

    private static class


    private Souls () {}
}
