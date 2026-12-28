package com.carbon.mixin;

import com.carbon.blacklantern.BlackPowers;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.amble.core.BrightestDayAttachments;
import dev.amble.core.ringpowers.LanternCorps;
import dev.amble.core.ringpowers.RingPower;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(BrightestDayAttachments.class)
public class BrightestDayAttachmentsMixin {
    @ModifyExpressionValue(method = "sync", at = @At(value = "INVOKE",
            target = "Ldev/amble/core/ringpowers/RingPowerRegistry;forCorps(Ldev/amble/core/ringpowers/LanternCorps;Ldev/amble/core/ringpowers/LanternCorps;Ljava/util/Set;)Ljava/util/List;"))
    private static List<RingPower<?>> blacklantern$copyRed(List<RingPower<?>> available, ServerPlayer player, LanternCorps corps) {
        return corps == LanternCorps.BLACK ? BlackPowers.of(player) : available;
    }
}
