package com.carbon.mixin;

import dev.amble.core.ringpowers.CorpsArsenal;
import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RingPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RingPower.class)
public abstract class RingPowerMixin {

    //Black Lanterns now have powers!
    @Inject(method = "isAvailableTo", at = @At("HEAD"), cancellable = true)
    private void blackestnight$sharedPowers(LanternCorps corps, CallbackInfoReturnable<Boolean> cir) {
        if (corps != LanternCorps.BLACK) return;
        RingPower<?> self = (RingPower<?>) (Object) this;
        if (self.corps().containsAll(CorpsArsenal.SHARED)) cir.setReturnValue(true);
    }
}
