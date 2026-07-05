package com.ombremoon.playingcards;

import com.ombremoon.playingcards.client.CardValueProperty;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.resources.Identifier;

public class PlayingCardsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // ID_MAPPER is private in vanilla (only filled by bootstrap()); made
        // accessible via playingcards.accesswidener. put() itself is public.
        RangeSelectItemModelProperties.ID_MAPPER.put(
                Identifier.fromNamespaceAndPath(PlayingCards.MODID, "value"),
                CardValueProperty.MAP_CODEC);
    }
}
