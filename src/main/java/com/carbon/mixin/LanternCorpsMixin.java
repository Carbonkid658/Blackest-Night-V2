package com.carbon.mixin;

import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RingPowerCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LanternCorps.class)
public abstract class LanternCorpsMixin {

    // Black rings charge
    @Inject(method = "hasRingPower", at = @At("HEAD"), cancellable = true)
    private void blackestnight$useCharge(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == LanternCorps.BLACK) cir.setReturnValue(true);
    }

    // Black rings constructs
    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void blackestnight$allowConstructs(RingPowerCategory category, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == LanternCorps.BLACK) cir.setReturnValue(true);
    }
}