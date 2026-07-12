package com.ombremoon.playingcards.client;

import com.mojang.serialization.MapCodec;
import com.ombremoon.playingcards.init.ModDataComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

public class CardSkinProperty implements RangeSelectItemModelProperty {
    public static final MapCodec<CardSkinProperty> MAP_CODEC = MapCodec.unit(new CardSkinProperty());

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        Byte skin = stack.get(ModDataComponents.SKIN_ID);
        // -1 sits below every threshold, so a card without the component
        // falls through to the range_dispatch "fallback" model.
        return skin == null ? -1.0F : skin.floatValue();
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
