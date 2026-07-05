package com.ombremoon.playingcards.client;

import com.mojang.serialization.MapCodec;
import com.ombremoon.playingcards.init.ModDataComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

public class CardValueProperty implements RangeSelectItemModelProperty {
    public static final MapCodec<CardValueProperty> MAP_CODEC = MapCodec.unit(new CardValueProperty());

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        Byte value = stack.get(ModDataComponents.VALUE);
        // -1 sits below every threshold, so a card without the component
        // falls through to the range_dispatch "fallback" model.
        return value == null ? -1.0F : value.floatValue();
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
