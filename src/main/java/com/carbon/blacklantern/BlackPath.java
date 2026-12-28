package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.amble.core.items.PowerRingItem;
import dev.amble.core.loyalty.RingBonds;
import dev.amble.core.loyalty.RingLoyalty;
import dev.amble.core.progression.OrangeDuels;
import dev.amble.core.progression.RingOffers;
import dev.amble.core.ringpowers.LanternCorps;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.ToIntFunction;

public final class BlackPath {
    public static final ResourceKey<DamageType> REFUSED = ResourceKey.create(Registries.DAMAGE_TYPE, BlackestNightV2.id("refused"));
    private static final int RISE_TICKS = 20 * 10;

    private record Step(int goal, ToIntFunction<LivingEntity> points) {}

    private static final Set<EntityType<?>> VILLAGER_FAMILY = Set.of(EntityTypes.VILLAGER, EntityTypes.WANDERING_TRADER,
            EntityTypes.PILLAGER, EntityTypes.VINDICATOR, EntityTypes.EVOKER, EntityTypes.ILLUSIONER, EntityTypes.WITCH);

    private static final Set<UUID> DYING_BEARERS = new HashSet<>();

    private static final List<Step> STEPS = List.of(
            new Step(25, victim -> victim instanceof Mob ? 1 : 0),
            new Step(30, victim -> VILLAGER_FAMILY.contains(victim.getType()) ? 1 : 0),
            new Step(2, victim -> is(victim,
                    EntityTypes.ENDER_DRAGON) ? 2 : is(victim, EntityTypes.ELDER_GUARDIAN) ? 1 : 0),
            new Step(3, victim -> is(victim, EntityTypes.WITHER) || is(victim,
                    EntityTypes.WARDEN) ? 3 : DYING_BEARERS.contains(victim.getUUID()) ? 1 : 0));

    public record Progress(int completed, int count, boolean bonded) {
        public static final Progress NONE = new Progress(0, 0, false);

        public static final Codec<Progress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.optionalFieldOf("completed", 0).forGetter(Progress::completed),
                Codec.INT.optionalFieldOf("count", 0).forGetter(Progress::count),
                Codec.BOOL.optionalFieldOf("bonded", false).forGetter(Progress::bonded)
        )
                .apply(instance, Progress::new));
    }

    public static final AttachmentType<Progress> PROGRESS =
            AttachmentRegistry.<Progress>builder()
                    .initializer(() -> Progress.NONE)
                    .persistent(Progress.CODEC)
                    .copyOnDeath()
                    .buildAndRegister(BlackestNightV2.id("path"));

    private static final Set<UUID> CHOOSING = new HashSet<>();

    public static void init() {
        ServerLivingEntityEvents.ALLOW_DEATH.register(BlackPath::allowDeath);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source,
                                                        amount) -> !CHOOSING.contains(victim.getUUID()));
        ServerLivingEntityEvents.AFTER_DEATH.register(BlackPath::onDeath);
        ServerPlayConnectionEvents.DISCONNECT.register((handler,
                                                        server) -> CHOOSING.remove(handler.player.getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            CHOOSING.clear();
            DYING_BEARERS.clear();
        });

        ServerTickEvents.END_SERVER_TICK.register(BlackPath::tick);
    }

    public static boolean choosing(ServerPlayer player) {
        return CHOOSING.contains(player.getUUID());
    }

    public static Progress get(ServerPlayer player) {
        return player.getAttachedOrElse(PROGRESS, Progress.NONE);
    }

    private static boolean unbound(ServerPlayer player) {
        return !RingBonds.bonded(player) && PowerRingItem.getWornRing(player).isEmpty();
    }

    private static boolean allowDeath(LivingEntity victim, DamageSource source, float amount) {
        if (!(victim instanceof ServerPlayer player)) return true;
        if (unbound(player)) DYING_BEARERS.remove(player.getUUID());
        else DYING_BEARERS.add(player.getUUID());
        if (get(player).completed() < STEPS.size() || !unbound(player) || !byOwnHand(player, source)) return true;
        if (RingLoyalty.awaiting(player) || OrangeDuels.involved(player.level().getServer(), player.getUUID())) return true;

        player.setHealth(1.0F);
        CHOOSING.add(player.getUUID());
        player.sendSystemMessage(Component.translatable("message.blacklantern.offer").withStyle(ChatFormatting.ITALIC)
                .withColor(LanternCorps.BLACK.color()));
        RingLoyalty.offer(player, RingOffers.forge(LanternCorps.BLACK, player), new RingLoyalty.Offer() {

           @Override
            public boolean accept(ServerPlayer bearer, ItemStack ring) {
                return rise(bearer);
            }

            @Override
            public void refuse(ServerPlayer bearer, ItemStack ring) {
                fall(bearer);
            }
        });

        return false;
    }

    private static boolean byOwnHand(ServerPlayer player, DamageSource source) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD)) return false;
        return source.getEntity() == null || source.getEntity() == player;
    }

    private static boolean rise(ServerPlayer player) {
        CHOOSING.remove(player.getUUID());
        player.setAttached(PROGRESS, new Progress(STEPS.size(), 0, true));
        player.setHealth(player.getMaxHealth());
        player.clearFire();
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, RISE_TICKS));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, RISE_TICKS, 4));
        return true;
    }

    private static void fall(ServerPlayer player) {
        CHOOSING.remove(player.getUUID());
        player.setAttached(PROGRESS, Progress.NONE);
        player.sendSystemMessage(Component.translatable("message.blacklantern.declined").withStyle(ChatFormatting.ITALIC)
                .withColor(LanternCorps.BLACK.color()));
        player.hurtServer(player.level(), player.level().damageSources().source(REFUSED), Float.MAX_VALUE);
    }

    private static void onDeath(LivingEntity victim, DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer killer && killer != victim) advance(killer, victim);
        DYING_BEARERS.remove(victim.getUUID());
    }

    private static void advance(ServerPlayer killer, LivingEntity victim) {
        Progress progress = get(killer);
        if (progress.completed() >= STEPS.size() || !unbound(killer)) return;
        Step step = STEPS.get(progress.completed());
        int points = step.points().applyAsInt(victim);
        if (points <= 0) return;

        int number = progress.completed() + 1;
        int count = Math.min(step.goal(), progress.count() + points);
        int color = LanternCorps.BLACK.color();
        killer.sendOverlayMessage(Component.translatable("message.blacklantern.step" + number, count, step.goal())
                .withColor(color));
        if (count < step.goal()) {
            killer.setAttached(PROGRESS, new Progress(progress.completed(), count, false));
            return;
        }

        killer.setAttached(PROGRESS, new Progress(number, 0, false));

        killer.sendSystemMessage(Component.translatable("message.blacklantern.done", number, STEPS.size()).withStyle(ChatFormatting.BOLD)
                .withColor(color));

        if (number == STEPS.size()) {
            killer.sendSystemMessage(Component.translatable("message.blacklantern.ready").withStyle(ChatFormatting.ITALIC)
                    .withColor(color));
        }
    }

    private static void tick(MinecraftServer server) {
        CHOOSING.removeIf(id -> server.getPlayerList().getPlayer(id)
                instanceof ServerPlayer player && !RingLoyalty.awaiting(player));

        if (server.getTickCount() % 20 != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean bonded = RingBonds.owned(server, player.getUUID())
                    .map(entry -> entry.getValue().corps() == LanternCorps.BLACK).orElse(false);

            Progress progress = get(player);
            if (bonded && !progress.bonded()) {
                player.setAttached(PROGRESS, new Progress(progress.completed(), progress.count(), true));
            }

            else if (!bonded && progress.bonded() && !BlackSouls.wearsBlack(player)) {
            }
        }
    }

    private static boolean is(LivingEntity victim, EntityType<?> type) {
        return victim.getType() == type;
    }

    private BlackPath() {}
}
