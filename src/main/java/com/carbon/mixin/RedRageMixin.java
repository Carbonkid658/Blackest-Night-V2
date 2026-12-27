package com.carbon.mixin;

import com.carbon.blacklantern.Souls;
import dev.amble.core.items.PowerRingItem;
import dev.amble.core.ringpowers.RedRage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedRage.class)
public abstract class RedRageMixin {

    @Inject(method = "scale", at = @At("RETURN"), cancellable = true)
    private static void blackestnight$soulsDamage(LivingEntity victim, DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (!(source.getEntity() instanceof ServerPlayer attacker) || attacker == victim) return;
        if (!Souls.isBlackLantern(attacker) || !PowerRingItem.hasCharge(attacker)) return;
        cir.setReturnValue(cir.getReturnValue() * Souls.damageMultiplier(attacker));
    }
}
