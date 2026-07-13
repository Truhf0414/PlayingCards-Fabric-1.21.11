package com.ombremoon.playingcards.init;

import com.ombremoon.playingcards.PlayingCards;
import com.ombremoon.playingcards.block.BlockBarStool;
import com.ombremoon.playingcards.block.BlockPokerTable;
import com.ombremoon.playingcards.block.base.BlockItemBase;
import com.ombremoon.playingcards.item.ItemCard;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.item.ItemCardDeck;
import com.ombremoon.playingcards.item.ItemPokerChip;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModItems {
    // Blocks (mirror upstream InitItems: BLOCKS + ITEMS + TABS share one file).
    public static Block POKER_TABLE;
    public static Block BAR_STOOL;

    // Items (block items + card chain + chips).
    public static Item POKER_TABLE_ITEM;
    public static Item BAR_STOOL_ITEM;
    public static Item CARD_DECK;
    public static Item CARD_COVERED;
    public static Item CARD;
    public static Item POKER_CHIP_WHITE;
    public static Item POKER_CHIP_RED;
    public static Item POKER_CHIP_BLUE;
    public static Item POKER_CHIP_GREEN;
    public static Item POKER_CHIP_BLACK;

    public static void init() {
        ResourceKey<Block> pokerTableKey = ResourceKey.create(Registries.BLOCK, id("poker_table"));
        POKER_TABLE = Registry.register(BuiltInRegistries.BLOCK, pokerTableKey,
                new BlockPokerTable(BlockBehaviour.Properties.of().setId(pokerTableKey).sound(SoundType.WOOD).strength(1.0F).noCollision()));

        ResourceKey<Block> barStoolKey = ResourceKey.create(Registries.BLOCK, id("bar_stool"));
        BAR_STOOL = Registry.register(BuiltInRegistries.BLOCK, barStoolKey,
                new BlockBarStool(BlockBehaviour.Properties.of().setId(barStoolKey)));

        POKER_TABLE_ITEM = registerItem("poker_table", key -> new BlockItemBase(POKER_TABLE, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        BAR_STOOL_ITEM = registerItem("bar_stool", key -> new BlockItemBase(BAR_STOOL, new Item.Properties().setId(key).useBlockDescriptionPrefix()));

        CARD_DECK = registerItem("card_deck", key -> new ItemCardDeck(new Item.Properties().setId(key)));
        CARD_COVERED = registerItem("card_covered", key -> new ItemCardCovered(new Item.Properties().setId(key)));
        CARD = registerItem("card", key -> new ItemCard(new Item.Properties().setId(key)));
        POKER_CHIP_WHITE = registerItem("poker_chip_white", key -> new ItemPokerChip((byte)0, 1, new Item.Properties().setId(key)));
        POKER_CHIP_RED = registerItem("poker_chip_red", key -> new ItemPokerChip((byte)1, 5, new Item.Properties().setId(key)));
        POKER_CHIP_BLUE = registerItem("poker_chip_blue", key -> new ItemPokerChip((byte)2, 10, new Item.Properties().setId(key)));
        POKER_CHIP_GREEN = registerItem("poker_chip_green", key -> new ItemPokerChip((byte)3, 25, new Item.Properties().setId(key)));
        POKER_CHIP_BLACK = registerItem("poker_chip_black", key -> new ItemPokerChip((byte)4, 100, new Item.Properties().setId(key)));

        registerTab();
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(PlayingCards.MODID, name);
    }

    private static <T extends Item> T registerItem(String name, Function<ResourceKey<Item>, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(key));
    }

    private static void registerTab() {
        ResourceKey<CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("playingcards"));
        CreativeModeTab tab = FabricItemGroup.builder()
                .icon(() -> new ItemStack(CARD))
                .title(Component.translatable("itemGroup.playingcards.tab"))
                .displayItems((params, output) -> {
                    // Mirror upstream filter !(instanceof ItemCardCovered): since ItemCard
                    // extends ItemCardCovered, BOTH card and card_covered are omitted here.
                    // ItemCardDeck expands to its 4 skins via fillItemGroup.
                    output.accept(new ItemStack(POKER_TABLE_ITEM));
                    output.accept(new ItemStack(BAR_STOOL_ITEM));
                    ((ItemCardDeck)CARD_DECK).fillItemGroup(output);
                    output.accept(new ItemStack(POKER_CHIP_WHITE));
                    output.accept(new ItemStack(POKER_CHIP_RED));
                    output.accept(new ItemStack(POKER_CHIP_BLUE));
                    output.accept(new ItemStack(POKER_CHIP_GREEN));
                    output.accept(new ItemStack(POKER_CHIP_BLACK));
                })
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key, tab);
    }
}
