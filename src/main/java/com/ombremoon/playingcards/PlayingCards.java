package com.ombremoon.playingcards;

import com.mojang.logging.LogUtils;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModEntityDataSerializers;
import com.ombremoon.playingcards.init.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

public class PlayingCards implements ModInitializer {
    public static final String MODID = "playingcards";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        // Common (server+client) initialization here.
        // Anything client-only goes in PlayingCardsClient.
        // Order is load-bearing, mirroring upstream CommonClass.init:
        // components → entity-data serializers → entities → items → BE types → recipes.
        // Serializers must register before any entity class loads (their static
        // defineId fields reference them).
        ModDataComponents.init();
        ModEntityDataSerializers.init();
        ModItems.init();
    }
}
