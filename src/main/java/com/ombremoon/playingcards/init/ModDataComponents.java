package com.ombremoon.playingcards.init;

import com.mojang.serialization.Codec;
import com.ombremoon.playingcards.PlayingCards;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public class ModDataComponents {
    // Upstream parity (InitDataComponents): declaration order and codec pairs
    // mirror 2.0.1-neoforge exactly — persistent codecs decide saved-data tag
    // types, network codecs decide wire format. VALUE stays Byte (not int) for
    // saved-stack ByteTag compatibility.
    public static DataComponentType<UUID> OWNER_ID;
    public static DataComponentType<String> OWNER_NAME;
    public static DataComponentType<Byte> VALUE;
    public static DataComponentType<UUID> DECK_ID;
    public static DataComponentType<Byte> SKIN_ID;
    public static DataComponentType<Boolean> COVERED;

    public static void init() {
        OWNER_ID = register("owner_id",
                DataComponentType.<UUID>builder()
                        .persistent(UUIDUtil.CODEC)
                        .networkSynchronized(UUIDUtil.STREAM_CODEC)
                        .build());
        OWNER_NAME = register("owner_name",
                DataComponentType.<String>builder()
                        .persistent(Codec.STRING)
                        .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                        .build());
        VALUE = register("value",
                DataComponentType.<Byte>builder()
                        .persistent(Codec.BYTE)
                        .networkSynchronized(ByteBufCodecs.BYTE)
                        .build());
        DECK_ID = register("deck_id",
                DataComponentType.<UUID>builder()
                        .persistent(UUIDUtil.CODEC)
                        .networkSynchronized(UUIDUtil.STREAM_CODEC)
                        .build());
        SKIN_ID = register("skin_id",
                DataComponentType.<Byte>builder()
                        .persistent(Codec.BYTE)
                        .networkSynchronized(ByteBufCodecs.BYTE)
                        .build());
        COVERED = register("covered",
                DataComponentType.<Boolean>builder()
                        .persistent(Codec.BOOL)
                        .networkSynchronized(ByteBufCodecs.BOOL)
                        .build());
    }

    private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
        return Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                Identifier.fromNamespaceAndPath(PlayingCards.MODID, name),
                type);
    }
}
