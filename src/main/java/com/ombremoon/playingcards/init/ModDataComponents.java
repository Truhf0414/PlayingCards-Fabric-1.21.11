package com.ombremoon.playingcards.init;

import com.mojang.serialization.Codec;
import com.ombremoon.playingcards.PlayingCards;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public class ModDataComponents {
    // Upstream parity (InitDataComponents.VALUE): Byte, not int — the codec pair
    // must stay Codec.BYTE + ByteBufCodecs.BYTE for saved-stack ByteTag and
    // network wire-format compatibility with 2.0.1-neoforge data.
    public static DataComponentType<Byte> VALUE;

    public static void init() {
        VALUE = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                Identifier.fromNamespaceAndPath(PlayingCards.MODID, "value"),
                DataComponentType.<Byte>builder()
                        .persistent(Codec.BYTE)
                        .networkSynchronized(ByteBufCodecs.BYTE)
                        .build());
    }
}
