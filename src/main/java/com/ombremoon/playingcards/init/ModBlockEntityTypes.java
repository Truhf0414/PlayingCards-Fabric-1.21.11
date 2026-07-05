package com.ombremoon.playingcards.init;

import com.ombremoon.playingcards.PlayingCards;
import com.ombremoon.playingcards.tileentity.TileEntityPokerTable;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntityTypes {
    public static BlockEntityType<TileEntityPokerTable> POKER_TABLE;

    public static void init() {
        Identifier identifier = Identifier.fromNamespaceAndPath(PlayingCards.MODID, "poker_table");
        POKER_TABLE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                identifier,
                FabricBlockEntityTypeBuilder.create(TileEntityPokerTable::new, ModItems.POKER_TABLE).build());
    }
}
