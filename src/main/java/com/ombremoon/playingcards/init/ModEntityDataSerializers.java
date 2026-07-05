package com.ombremoon.playingcards.init;

import com.ombremoon.playingcards.PlayingCards;
import com.ombremoon.playingcards.util.ArrayHelper;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricTrackedDataRegistry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;

public class ModEntityDataSerializers {
    // Upstream parity (InitEntityDataSerializers.STACK): tracker value type stays
    // Byte[] with deep-copy semantics — copy() must clone, because the array is
    // mutable and dirty-flag detection relies on it (EntityStacked replaces the
    // whole array on change).
    public static final EntityDataSerializer<Byte[]> STACK = new EntityDataSerializer<Byte[]>() {
        public void write(FriendlyByteBuf buf, Byte[] bytes) {
            buf.writeByteArray(ArrayHelper.toPrimitive(bytes));
        }

        public Byte[] read(FriendlyByteBuf buf) {
            return ArrayHelper.toObject(buf.readByteArray());
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, Byte[]> codec() {
            return StreamCodec.of(this::write, this::read);
        }

        @Override
        public Byte[] copy(Byte[] bytes) {
            return ArrayHelper.clone(bytes);
        }
    };

    // 1.21.11 removed vanilla EntityDataSerializers.OPTIONAL_UUID; this replacement
    // rides the same custom-serializer pipeline as STACK. Wire format is mod-private
    // (both ends run this mod at the same version). NBT persistence of these UUIDs
    // is decoupled — entities store them via UUIDUtil.CODEC (vanilla IntArray tag).
    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID =
            EntityDataSerializer.forValueType(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC));

    public static void init() {
        // Fabric API blocks vanilla EntityDataSerializers.registerSerializer at
        // runtime (desync guard) and requires Identifier-keyed registration.
        // Must still run before any entity class loads (their static defineId
        // fields reference these serializers).
        FabricTrackedDataRegistry.register(id("stack"), STACK);
        FabricTrackedDataRegistry.register(id("optional_uuid"), OPTIONAL_UUID);
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(PlayingCards.MODID, name);
    }
}
