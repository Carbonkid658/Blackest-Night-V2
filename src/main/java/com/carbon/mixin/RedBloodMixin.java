package com.carbon.mixin;

import com.carbon.blacklantern.BlackSouls;
import dev.amble.core.ringpowers.RedBlood;
import dev.amble.core.ringpowers.RingPower;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RedBlood.class)
public class RedBloodMixin {
    @Inject(method = "onFired", at = @At("HEAD"))
    private static void blacklantern$spendSouls(ServerPlayer player, RingPower<?> power, CallbackInfo ci) {
        BlackSouls.onFired(player, power);
    }
}
