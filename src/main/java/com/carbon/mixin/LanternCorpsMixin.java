package com.carbon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.amble.core.ringpowers.LanternCorps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LanternCorps.class)
public class LanternCorpsMixin {
    @ModifyReturnValue(method = "hasRingPower", at = @At("RETURN"))
    private boolean blacklantern$useCharge(boolean original) {
        return original || (Object) this == LanternCorps.BLACK;
    }

    @ModifyReturnValue(method = "color", at = @At("RETURN"))
    private int blacklantern$lighten(int original) {
        return (Object) this == LanternCorps.BLACK ? 0x050505 : original;
    }
}
