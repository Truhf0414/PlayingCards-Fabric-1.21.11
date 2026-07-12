package com.ombremoon.playingcards.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.playingcards.entity.EntityCard;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Real renderer for EntityCard (the table-card). Mirrors upstream RenderEntityCard:
// build a transient card ItemStack from the entity's synced data, resolve it through
// the item-model pipeline (which reads Phase-4a's items/card*.json range_dispatch —
// the codec-#4 seam), then draw it once per stacked layer.
//
// 1.21.2+ render-state split: extractRenderState is the ONLY place we touch the entity
// (build + resolve the stack); submit only reads the snapshot. Item drawing moved from
// the old ItemRenderer.render(...BakedModel) to ItemStackRenderState.submit(...).
public class RenderEntityCard extends EntityRenderer<EntityCard, CardRenderState> {
    private final ItemModelResolver itemModelResolver;

    public RenderEntityCard(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public CardRenderState createRenderState() {
        return new CardRenderState();
    }

    @Override
    public void extractRenderState(EntityCard entity, CardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.rotation = entity.getRotation();
        state.count = entity.getStackAmount();
        // Guard against an unsynced / empty pile: getTopStackID would read an empty
        // stack. Leave item cleared; submit's isEmpty check then draws nothing.
        if (state.count <= 0) {
            state.item.clear();
            return;
        }
        ItemStack stack;
        if (entity.isCover()) {
            stack = new ItemStack(ModItems.CARD_COVERED);
            stack.set(ModDataComponents.SKIN_ID, entity.getSkinID());
        } else {
            stack = new ItemStack(ModItems.CARD);
            stack.set(ModDataComponents.VALUE, entity.getTopStackID());
        }
        // updateForNonLiving reads stack's item_model component -> Phase-4a dispatch.
        this.itemModelResolver.updateForNonLiving(state.item, stack, ItemDisplayContext.GROUND, entity);
    }

    @Override
    public void submit(CardRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!state.item.isEmpty()) {
            poseStack.pushPose();
            // Upstream pose transform, copied verbatim (version-independent math).
            poseStack.mulPose(Axis.YP.rotationDegrees(-state.rotation + 180.0F));
            poseStack.scale(1.5F, 1.5F, 1.5F);
            for (int i = 0; i < state.count; i++) {
                poseStack.pushPose();
                poseStack.translate(0.0, i * 0.003, 0.0);
                state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
                poseStack.popPose();
            }
            poseStack.popPose();
        }
        // super last (mirrors vanilla ItemEntityRenderer): renders leash/name-label
        // after the entity's own geometry.
        super.submit(state, poseStack, collector, cameraState);
    }
}
