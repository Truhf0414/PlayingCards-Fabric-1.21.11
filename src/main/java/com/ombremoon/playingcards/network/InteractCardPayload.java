package com.ombremoon.playingcards.network;

import com.ombremoon.playingcards.PlayingCards;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * C2S payload mirroring upstream network/InteractCardPayload. The vanilla parts
 * (CustomPacketPayload / Type / StreamCodec / ByteBufCodecs) are net.minecraft.*
 * shared by both loaders, so only the loader-specific registration + handler were
 * swapped for Fabric (see ModNetworking). Direction is C2S only; command "flipinv".
 */
public record InteractCardPayload(String command) implements CustomPacketPayload {
    public static final Type<InteractCardPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(PlayingCards.MODID, "interact_card"));

    public static final StreamCodec<RegistryFriendlyByteBuf, InteractCardPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, InteractCardPayload::command,
                    InteractCardPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
