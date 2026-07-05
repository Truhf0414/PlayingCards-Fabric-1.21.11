package com.ombremoon.playingcards.init;

import com.ombremoon.playingcards.PlayingCards;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItems {
    // Phase 1 walking skeleton: vanilla Item stand-in under the final id.
    // Phase 2 swaps the supplier for the ported ItemCard class chain.
    public static Item CARD;

    public static void init() {
        CARD = register("card", new Item.Properties().stacksTo(1));
    }

    private static Item register(String name, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM, Identifier.fromNamespaceAndPath(PlayingCards.MODID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }
}
