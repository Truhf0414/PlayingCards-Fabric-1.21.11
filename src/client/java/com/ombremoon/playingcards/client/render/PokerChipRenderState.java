package com.ombremoon.playingcards.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

// Render-state snapshot for EntityPokerChip. Unlike Card/Deck (one item stacked N times),
// a chip stack can be MIXED colors, so each layer needs its own resolved
// ItemStackRenderState. The array is sized to the gameplay cap (52) and allocated once;
// extractRenderState refills the first `count` entries each frame (updateForNonLiving
// clears+fills internally). Layers past `count` keep stale data but are never drawn (the
// submit loop is bounded by count). No rotation field — chips scatter, they don't face.
public class PokerChipRenderState extends EntityRenderState {
    public static final int MAX_CHIPS = 52; // EntityPokerChip caps the stack at 52
    public final ItemStackRenderState[] layers = new ItemStackRenderState[MAX_CHIPS];
    public int count;

    public PokerChipRenderState() {
        for (int i = 0; i < this.layers.length; i++) {
            this.layers[i] = new ItemStackRenderState();
        }
    }
}
