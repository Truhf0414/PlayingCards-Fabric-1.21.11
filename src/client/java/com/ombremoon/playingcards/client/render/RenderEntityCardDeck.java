package com.ombremoon.playingcards.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Real renderer for EntityCardDeck. A deck is always a face-down covered stack, so it
// builds one CARD_COVERED item carrying the deck's SKIN_ID and resolves it through the
// same item-model dispatch as Card (skin_id -> card_deck back). Draws stackAmount+2
// layers — the +2 is upstream's visual base (a deck shows a stack even when empty), so
// unlike Card there is no getTopStackID read and no empty-pile guard.
// Reuses CardRenderState (identical shape: item + rotation + count).
public class RenderEntityCardDeck extends EntityRenderer<EntityCardDeck, CardRenderState> {
    private final ItemModelResolver itemModelResolver;

    public RenderEntityCardDeck(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public CardRenderState createRenderState() {
        return new CardRenderState();
    }

    @Override
    public void extractRenderState(EntityCardDeck entity, CardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.rotation = entity.getRotation();
        state.count = entity.getStackAmount() + 2;
        ItemStack stack = new ItemStack(ModItems.CARD_COVERED);
        stack.set(ModDataComponents.SKIN_ID, entity.getSkinID());
        this.itemModelResolver.updateForNonLiving(state.item, stack, ItemDisplayContext.GROUND, entity);
    }

    @Override
    public void submit(CardRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        CardRenderHelper.submitFlatStack(state.item, state.rotation, state.count, poseStack, collector, state.lightCoords, state.outlineColor);
        super.submit(state, poseStack, collector, cameraState);
    }
}
