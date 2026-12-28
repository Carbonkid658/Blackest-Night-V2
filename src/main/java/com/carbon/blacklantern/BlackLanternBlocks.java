package com.carbon.blacklantern;

import com.carbon.BlackestNightV2;
import dev.amble.BrightestDay;
import dev.amble.core.forge.BatteryCoreBlock;
import dev.amble.core.ringpowers.LanternCorps;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public final class BlackLanternBlocks {
    public static final Block BLACK_BATTERY_CORE = register("black_battery_core",
            properties -> new BatteryCoreBlock(LanternCorps.BLACK, () ->
                    Blocks.DEEPSLATE_TILES, properties.strength(5.0F, 1200.0F)
                    .requiresCorrectToolForDrops().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.DEEPSLATE_TILES)
                    .lightLevel(_ -> 15)));

    public static final Block BLACK_BATTERY_FRAME = register("black_battery_frame",
            properties -> new BlackFrameBlock(properties.strength(5.0F, 1200.0F)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .noOcclusion().sound(SoundType.DEEPSLATE_TILES)));

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, BlackestNightV2.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(BlockBehaviour.Properties.of().setId(key)));
    }

    public static void init() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BlackestNightV2.id("black_battery_core"));
        Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(BLACK_BATTERY_CORE, new Item.Properties()
                .setId(key).useBlockDescriptionPrefix()));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                        BrightestDay.id("brightest_day"))).register(output ->
                output.accept(BLACK_BATTERY_CORE));
    }

    private BlackLanternBlocks() {}
}
