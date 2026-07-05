package com.ombremoon.playingcards.init;

import com.ombremoon.playingcards.PlayingCards;
import com.ombremoon.playingcards.recipes.CardDeckRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class ModRecipes {
    public static RecipeSerializer<CardDeckRecipe> DECK;

    public static void init() {
        Identifier identifier = Identifier.fromNamespaceAndPath(PlayingCards.MODID, "deck");
        DECK = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, identifier, new CustomRecipe.Serializer<>(CardDeckRecipe::new));
    }
}
