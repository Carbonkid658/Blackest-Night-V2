package com.carbon.mixin;

import com.carbon.blacklantern.BlackLanternBlocks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.amble.core.forge.CentralPowerBattery;
import dev.amble.core.progression.WorldProgress;
import dev.amble.core.ringpowers.LanternCorps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CentralPowerBattery.class)
public abstract class CentralPowerBatteryMixin {
    @Shadow
    private static List<BlockPos> structure(BlockPos core, Direction.Axis arms) {
        throw new AssertionError();
    }

    @ModifyReturnValue(method = "required", at = @At("RETURN"))
    private static boolean blacklantern$needBattery(boolean original, LanternCorps corps) {
        return original || corps == LanternCorps.BLACK;
    }

    @Inject(method = "seek", at = @At("HEAD"), cancellable = true)
    private static void blacklantern$noSending(ServerLevel level, WorldProgress.Battery battery, ItemEntity item, CallbackInfo ci) {
        if (battery.corps() == LanternCorps.BLACK) ci.cancel();
    }

    @Inject(method = "conceal", at = @At("TAIL"))
    private static void blacklantern$hideShell(ServerLevel level, BlockPos core, Block shell, Direction.Axis arms, CallbackInfo ci) {
        if (shell != Blocks.DEEPSLATE_TILES) return;
        for (BlockPos pos : structure(core, arms)) {
            if (level.getBlockState(pos).is(shell)) level.setBlockAndUpdate(pos, BlackLanternBlocks.BLACK_BATTERY_FRAME.defaultBlockState());
        }
    }
}
