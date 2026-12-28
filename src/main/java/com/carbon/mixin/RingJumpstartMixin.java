package com.carbon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.amble.core.items.PowerRingItem;
import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RingJumpstart;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RingJumpstart.class)
public class RingJumpstartMixin {
    @ModifyReturnValue(method = "deadRing", at = @At("RETURN"))
    private static ItemStack blacklantern$noFreeCharge(ItemStack ring) {
        return PowerRingItem.getCorps(ring).orElse(null) == LanternCorps.BLACK ? ItemStack.EMPTY : ring;
    }
}
