package com.carbon.mixin;

import com.carbon.blacklantern.BlackFrameBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.amble.core.forge.BatteryFrameBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BatteryFrameBlock.class)
public class BatteryFrameBlockMixin {
    @ModifyReturnValue(method = "original", at = @At("RETURN"))
    private static Block blacklantern$deepslate(Block original, BlockState state) {
        return state.getBlock() instanceof BlackFrameBlock ? Blocks.DEEPSLATE_TILES : original;
    }
}
