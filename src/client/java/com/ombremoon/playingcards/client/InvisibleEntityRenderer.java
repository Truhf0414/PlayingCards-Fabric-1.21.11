package com.ombremoon.playingcards.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

// Minimal no-op renderer. 1.21.11 tolerates a missing entity renderer at startup
// (EntityRenderers.validateRegistrations passes), but NPEs in
// EntityRenderDispatcher.shouldRender the moment the entity enters view — so every
// summonable entity needs a non-null renderer. This draws nothing: createRenderState
// returns the base state and render() is left as the no-op default.
// As of Phase 4b this is used only for DICE and SEAT — both terminal invisible by
// upstream design (RenderEntityDice.render is empty; Seat has no geometry).
// CARD / CARD_DECK / POKER_CHIP now have real renderers (client/render/).
public class InvisibleEntityRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
    public InvisibleEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
