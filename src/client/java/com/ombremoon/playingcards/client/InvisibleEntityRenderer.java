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
// EntitySeat's is terminal (invisible by design); the other 4 are the Phase-4
// hand-off to real renderers (recorded in hook-map).
public class InvisibleEntityRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
    public InvisibleEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
