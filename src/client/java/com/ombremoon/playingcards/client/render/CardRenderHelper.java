package com.ombremoon.playingcards.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

// Shared draw for the flat card-stack entities (Card, CardDeck): rotate to the entity's
// facing, scale up, then draw the resolved item once per stacked layer with a tiny
// vertical offset. Pose math copied verbatim from upstream RenderEntityCard/CardDeck
// (version-independent — only the per-item draw call changed for 1.21.2+).
public final class CardRenderHelper {
    private CardRenderHelper() {
    }

    public static void submitFlatStack(ItemStackRenderState item, float rotation, int count,
                                       PoseStack poseStack, SubmitNodeCollector collector,
                                       int light, int outlineColor) {
        if (item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-rotation + 180.0F));
        poseStack.scale(1.5F, 1.5F, 1.5F);
        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0, i * 0.003, 0.0);
            item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, outlineColor);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
