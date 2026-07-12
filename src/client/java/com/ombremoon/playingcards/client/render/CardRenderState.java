package com.ombremoon.playingcards.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

// Render-state snapshot for EntityCard. Extends the base EntityRenderState (NOT
// ItemClusterRenderState) and carries its own ItemStackRenderState: our layer count
// is the entity's card-pile height, not an ItemStack.getCount() bucket, so the
// vanilla cluster state's count/seed semantics don't apply. `item` is resolved once
// per frame in RenderEntityCard.extractRenderState (updateForNonLiving clears+refills
// it internally, so it's reused, never re-allocated per frame).
public class CardRenderState extends EntityRenderState {
    public final ItemStackRenderState item = new ItemStackRenderState();
    public float rotation;
    public int count;
}
