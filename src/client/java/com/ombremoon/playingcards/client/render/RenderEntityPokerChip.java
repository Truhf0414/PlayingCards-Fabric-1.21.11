package com.ombremoon.playingcards.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.playingcards.entity.EntityPokerChip;
import com.ombremoon.playingcards.item.ItemPokerChip;
import java.util.Random;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Real renderer for EntityPokerChip. Each stacked chip can be a different color, so a chip
// item is built and resolved per layer (getIDAt(i) -> chip item -> its own model), then
// drawn with the upstream per-layer scatter + flat rotation.
//
// The random scatter is deterministic per layer index, so the offsets are precomputed once
// here. Upstream called `new Random(i*seed)` inside the render loop every frame — same
// values, but that allocated in a hot path; this reproduces the exact values with zero
// per-frame allocation.
public class RenderEntityPokerChip extends EntityRenderer<EntityPokerChip, PokerChipRenderState> {
    private static final double[] SCATTER_X = new double[PokerChipRenderState.MAX_CHIPS];
    private static final double[] SCATTER_Z = new double[PokerChipRenderState.MAX_CHIPS];

    static {
        for (int i = 0; i < PokerChipRenderState.MAX_CHIPS; i++) {
            SCATTER_X[i] = new Random(i * 200000L).nextDouble() * 0.05 - 0.025;
            SCATTER_Z[i] = new Random(i * 100000L).nextDouble() * 0.05 - 0.025;
        }
    }

    private final ItemModelResolver itemModelResolver;

    public RenderEntityPokerChip(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public PokerChipRenderState createRenderState() {
        return new PokerChipRenderState();
    }

    @Override
    public void extractRenderState(EntityPokerChip entity, PokerChipRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        int n = Math.min(entity.getStackAmount(), PokerChipRenderState.MAX_CHIPS);
        state.count = n;
        for (int i = 0; i < n; i++) {
            ItemStack chip = new ItemStack(ItemPokerChip.getPokerChip(entity.getIDAt(i)));
            this.itemModelResolver.updateForNonLiving(state.layers[i], chip, ItemDisplayContext.GROUND, entity);
        }
    }

    @Override
    public void submit(PokerChipRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        // Upstream pose, copied verbatim.
        poseStack.pushPose();
        poseStack.translate(0.0, 0.01, 0.07);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        for (int i = 0; i < state.count; i++) {
            ItemStackRenderState layer = state.layers[i];
            if (layer.isEmpty()) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(SCATTER_X[i], 0.0, SCATTER_Z[i]);
            poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
            poseStack.translate(0.0, 0.0, i * 0.032);
            layer.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
