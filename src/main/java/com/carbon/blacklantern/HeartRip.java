package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import dev.amble.core.ringpowers.LanternCorps;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

public final class HeartRip {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            BlackestNightV2.id("heart_rip"));
    private static final Set<EntityType<?>> BOSSES = Set.of(EntityTypes.WITHER, EntityTypes.ENDER_DRAGON, EntityTypes.WARDEN);

    public static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer killer)
                    || !(entity instanceof LivingEntity victim)) return InteractionResult.PASS;
            return rip(killer, victim) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });
    }

    public static boolean ready(ServerPlayer killer, LivingEntity victim) {
        if (killer == victim || killer.isSpectator() || !killer.getMainHandItem().isEmpty()
                || !BlackSouls.wearsBlack(killer)) return false;
        if (!victim.isAlive() || !allowed(killer, victim)) return false;
        return victim.getHealth() <= victim.getMaxHealth() * BlackLanternConfig.get().heartRipHealthPercent / 100.0F;
    }

    private static boolean allowed(ServerPlayer killer, LivingEntity victim) {
        if (victim instanceof Player player) return !player.getAbilities().invulnerable && killer.canHarmPlayer(player);
        return victim instanceof Mob && !victim.isInvulnerable() && !BOSSES.contains(victim.getType());
    }

    public static boolean rip(ServerPlayer killer, LivingEntity victim) {
        if (!ready(killer, victim)) return false;
        ServerLevel level = killer.level();
        if (!victim.hurtServer(level, level.damageSources().source(DAMAGE, killer)
                , Float.MAX_VALUE)) return false;

        level.sendParticles(new DustParticleOptions(LanternCorps.RED.color(),
                1.6F), victim.getX(), victim.getY(0.7), victim.getZ(), 30,
                0.2, 0.3, 0.2, 0.0);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.WARDEN_HEARTBEAT,
                SoundSource.PLAYERS, 3.0F, 1.0F);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_ATTACK_CRIT,
                SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }

    private HeartRip() {}
}

