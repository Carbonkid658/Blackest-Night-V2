package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RingPowerRegistry;
import dev.amble.core.ringpowers.constructs.ConstructRingPower;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

public final class HeartRip extends ConstructRingPower {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            BlackestNightV2.id("heart_rip"));
    public static final HeartRip POWER = new HeartRip();

    private static final Set<EntityType<?>> BOSSES = Set.of(EntityTypes.WITHER, EntityTypes.ENDER_DRAGON, EntityTypes.WARDEN);
    private static final double RANGE = 5.0;
    private static final int COOLDOWN_TICKS = 20;
    private static final int MESSAGE_COLOR = 0x9FE8E0;

    private HeartRip() {
        super(BlackestNightV2.id("heart_rip"), Set.of(LanternCorps.BLACK));
    }

    public static void init() {
        RingPowerRegistry.register(POWER);
    }

    @Override
    public int cooldownTicks(int size) {
        return COOLDOWN_TICKS;
    }

    @Override
    public void fire(ServerPlayer player, int radius, int color) {
        if (!(aim(player, RANGE).entity() instanceof LivingEntity victim) || !allowed(player, victim)) {
            tell(player, Component.translatable("message.blacklantern.heart_rip.no_target"));
            return;
        }
        int percent = BlackLanternConfig.get().heartRipHealthPercent;
        if (victim.getHealth() > victim.getMaxHealth() * percent / 100.0F) {
            tell(player, Component.translatable("message.blacklantern.heart_rip.too_strong", victim.getDisplayName(), percent));
            return;
        }
        rip(player, victim);
    }

    private static boolean allowed(ServerPlayer killer, LivingEntity victim) {
        if (victim instanceof Player player) return !player.getAbilities().invulnerable && killer.canHarmPlayer(player);
        return victim instanceof Mob &&
                !victim.isInvulnerable() && !BOSSES.contains(victim.getType());
    }

    private static void rip(ServerPlayer killer, LivingEntity victim) {
        ServerLevel level = killer.level();
        if (!victim.hurtServer(level, level.damageSources().source(DAMAGE, killer), Float.MAX_VALUE)) return;

        level.sendParticles(new DustParticleOptions(LanternCorps.RED.color(), 1.6F), victim.getX(), victim.getY(0.7), victim.getZ(), 30, 0.2, 0.3, 0.2, 0.0);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.WARDEN_HEARTBEAT,
                SoundSource.PLAYERS, 3.0F, 1.0F);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_ATTACK_CRIT,
                SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    private static void tell(ServerPlayer player, Component message) {
        player.sendOverlayMessage(message.copy().withColor(MESSAGE_COLOR));
    }
}

