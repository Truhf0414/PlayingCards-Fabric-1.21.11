package com.ombremoon.playingcards;

import com.ombremoon.playingcards.client.CardInteractHandler;
import com.ombremoon.playingcards.client.CardSkinProperty;
import com.ombremoon.playingcards.client.CardValueProperty;
import com.ombremoon.playingcards.client.InvisibleEntityRenderer;
import com.ombremoon.playingcards.client.render.RenderEntityCard;
import com.ombremoon.playingcards.client.render.RenderEntityCardDeck;
import com.ombremoon.playingcards.init.ModEntityTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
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
        RangeSelectItemModelProperties.ID_MAPPER.put(
                Identifier.fromNamespaceAndPath(PlayingCards.MODID, "skin_id"),
                CardSkinProperty.MAP_CODEC);

        // All 5 entity types need a non-null renderer or EntityRenderDispatcher.shouldRender
        // NPEs when they enter view (R4 verdict, api-changes phase-2). Minimal no-op
        // renderers for now; SEAT is terminal, the other 4 get real renderers in Phase 4.
        // Phase 4b batches A+B: CARD and CARD_DECK get real renderers; POKER_CHIP stays
        // invisible until batch C. DICE/SEAT terminal (invisible by upstream design).
        EntityRendererRegistry.register(ModEntityTypes.CARD, RenderEntityCard::new);
        EntityRendererRegistry.register(ModEntityTypes.CARD_DECK, RenderEntityCardDeck::new);
        EntityRendererRegistry.register(ModEntityTypes.POKER_CHIP, InvisibleEntityRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.DICE, InvisibleEntityRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SEAT, InvisibleEntityRenderer::new);

        // Left-click card flip (ClientPreAttackCallback). Sends the flipinv C2S
        // packet registered in ModNetworking on the common entrypoint.
        CardInteractHandler.register();
    }
}
