package com.carbon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.amble.core.BrightestDayComponents;
import dev.amble.core.progression.RingOffers;
import dev.amble.core.ringpowers.LanternCorps;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RingOffers.class)
public class RingOffersMixin {
    @ModifyReturnValue(method = "forge", at = @At("RETURN"))
    private static ItemStack blacklantern$startEmpty(ItemStack ring, LanternCorps corps, Player bearer) {
        if (corps == LanternCorps.BLACK) ring.set(BrightestDayComponents.POWER_TYPE, 0);
        return ring;
    }
}
