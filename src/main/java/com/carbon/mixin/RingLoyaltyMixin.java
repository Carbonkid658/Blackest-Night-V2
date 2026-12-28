package com.carbon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.amble.core.loyalty.RingLoyalty;
import dev.amble.core.ringpowers.LanternCorps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RingLoyalty.class)
public class RingLoyaltyMixin {
    @ModifyReturnValue(method = "asks", at = @At("RETURN"))
    private static boolean blacklantern$askFirst(boolean original, LanternCorps corps) {
        return original || corps == LanternCorps.BLACK;
    }
}
