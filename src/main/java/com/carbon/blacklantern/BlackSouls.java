package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import com.mojang.serialization.Codec;
import dev.amble.core.BrightestDayAttachments;
import dev.amble.core.attacks.area.BarrageManager;
import dev.amble.core.attacks.weapon.TurretManager;
import dev.amble.core.forge.CentralPowerBattery;
import dev.amble.core.items.PowerRingItem;
import dev.amble.core.progression.RingRanks;
import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RedBlood;
import dev.amble.core.ringpowers.RingPower;
import dev.amble.core.shields.ShieldManager;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BlackSouls {
    public static final int MAX = 100;
    private static final int DRAIN_PER_SECOND = 2;
    private static final int FIRE_COST = 2;
    private static final long IDLE_TICKS = 20L * 60L * 5L;

    public static final AttachmentType<Integer> SOULS =
            AttachmentRegistry.<Integer>builder()
                    .initializer(() -> 0)
                    .persistent(Codec.INT)
                    .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
                    .buildAndRegister(BlackestNightV2.id("souls"));

    private static final Map<UUID, Long> LAST_KILL = new HashMap<>();

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(BlackSouls::onDeath);
        ServerTickEvents.END_SERVER_TICK.register(BlackSouls::tick);
    }

    public static boolean wearsBlack(Player player) {
        return PowerRingItem.getWornCorps(player).orElse(null) == LanternCorps.BLACK;
    }

    public static int get(Player player) {
        return player.getAttachedOrElse(SOULS, 0);
    }

    public static boolean flowing(Player player) {
        return get(player) > 0;
    }

    private static void onDeath(LivingEntity victim, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer killer) || killer == victim || !wearsBlack(killer)) return;

        BlackLanternConfig config = BlackLanternConfig.get();

        int charge;

        if (victim instanceof Player) charge = config.chargePerPlayer;

        else if (victim instanceof Mob) charge = config.chargePerMob;

        else return;

        if (source.is(HeartRip.DAMAGE)) charge += Math.round(charge * config.heartRipBonusPercent / 100.0F);

        fuel(killer, charge);

        LAST_KILL.put(killer.getUUID(), now(killer.level().getServer()));

        set(killer, Math.min(MAX, get(killer) + config.soulsPerKill));
    }

    private static void fuel(ServerPlayer player, int amount) {
        ItemStack ring = PowerRingItem.getWornRing(player);

        if (ring.isEmpty() || amount <= 0 || CentralPowerBattery.severed(player.level()
                .getServer(), LanternCorps.BLACK)) return;

        int room = RingRanks.capacity(player, LanternCorps.BLACK) - PowerRingItem.getRingPower(ring);

        if (room <= 0) return;

        PowerRingItem.chargeRing(ring, Math.min(amount, room));

        if (ring == BrightestDayAttachments.getRing(player)) BrightestDayAttachments.setRing(player, ring);
    }

    public static void onFired(ServerPlayer player, RingPower<?> power) {
        if (RedBlood.isBorrowed(power) && wearsBlack(player)) spend(player, FIRE_COST);
    }

    private static void spend(ServerPlayer player, int amount) {
        int next = Math.max(0, get(player) - amount);
        set(player, next);
        if (next == 0) shatter(player);
    }

    private static void set(ServerPlayer player, int amount) {
        if (amount == get(player)) return;
        if (amount <= 0) player.removeAttached(SOULS);
        else player.setAttached(SOULS, amount);
    }

    private static boolean sustaining(ServerPlayer player) {
        UUID id = player.getUUID();
        return ShieldManager.latestCreatedAt(id) != Long.MIN_VALUE || TurretManager.latestCreatedAt(id) != Long.MIN_VALUE || BarrageManager.isFiring(player);
    }

    private static void shatter(ServerPlayer player) {
        boolean any = sustaining(player);
        BarrageManager.stop(player);
        ShieldManager.dismissAll(player.getUUID());
        TurretManager.dismissAll(player.getUUID());
        if (!any) return;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.sendOverlayMessage(Component.translatable("message.blacklantern.souls.dry").withColor(LanternCorps.BLACK.color()));
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        long now = now(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!flowing(player)) continue;
            long last = LAST_KILL.computeIfAbsent(player.getUUID(), id -> now);
            if (!wearsBlack(player) || now - last > IDLE_TICKS) {
                set(player, 0);
                shatter(player);
                continue;
            }
            if (sustaining(player)) spend(player, DRAIN_PER_SECOND);
        }

        LAST_KILL.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
    }

    private BlackSouls() {}
}
