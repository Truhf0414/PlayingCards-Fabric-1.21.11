package com.ombremoon.playingcards.network;

import com.ombremoon.playingcards.item.ItemCardCovered;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric replacement for upstream network/ModNetworking: registers the C2S
 * interact_card payload and its server-side handler. C2S only, no S2C (state
 * rides on data components / entity data sync).
 */
public class ModNetworking {
    public static void registerC2S() {
        // Order is load-bearing: the codec must be registered (on both ends) BEFORE
        // registerGlobalReceiver, otherwise the receiver call throws
        // IllegalArgumentException (verified against fabric-networking-api sources).
        PayloadTypeRegistry.playC2S().register(InteractCardPayload.TYPE, InteractCardPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(InteractCardPayload.TYPE, ModNetworking::handleInteractCard);
    }

    // Mirrors upstream InteractCardPayload.handleInteractCard: only "flipinv" is
    // accepted; flips the authoritative server-side main-hand covered card.
    private static void handleInteractCard(InteractCardPayload payload, ServerPlayNetworking.Context context) {
        if (!payload.command().equalsIgnoreCase("flipinv")) {
            return;
        }

        ServerPlayer player = context.player();
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.getItem() instanceof ItemCardCovered card) {
            card.flipCard(mainHand, player);
        }
    }
}
