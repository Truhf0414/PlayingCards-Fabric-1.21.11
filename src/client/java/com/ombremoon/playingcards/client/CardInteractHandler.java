package com.ombremoon.playingcards.client;

import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.InteractCardPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side left-click card flip. Fabric replacement for upstream
 * event/CardInteractEvent (NeoForge InputEvent.MouseButton.Post).
 *
 * <p>ClientPreAttackCallback fires every tick the attack key is held (not just on the
 * press tick); clickCount != 0 marks the press tick (mirrors upstream getAction() == 1).
 * Returning true cancels vanilla attack handling for that tick — both startAttack (click)
 * and continueAttack (hold-to-break). Because the callback re-fires on every held tick,
 * we must return true on ALL of them while a covered card is held; otherwise the hold
 * ticks (clickCount == 0) fall through to continueAttack and break the block. This is how
 * we replace upstream's keyAttack.setDown(false): upstream suppresses the key at the state
 * layer once, we suppress via per-tick interception instead.
 *
 * <p>The flip runs only on the press tick (optimistic, local); the authoritative flip
 * happens server-side via the flipinv packet (see ModNetworking). Only the main hand is
 * checked, mirroring upstream.
 */
public class CardInteractHandler {
    public static void register() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (client.screen != null) {
                return false;
            }

            ItemStack mainHand = player.getMainHandItem();
            if (mainHand.getItem() instanceof ItemCardCovered card) {
                // Flip only on the press tick (clickCount != 0), so holding the
                // button doesn't re-flip every tick.
                if (clickCount != 0) {
                    card.flipCard(mainHand, player);
                    ClientPlayNetworking.send(new InteractCardPayload("flipinv"));
                }
                // Return true on EVERY held tick, not just the press tick: the callback
                // re-fires while attack is held, and only a per-tick true keeps vanilla's
                // continueAttack (hold-to-break) cancelled. Returning false on the hold
                // ticks (clickCount == 0) lets block-breaking through — that was the bug.
                return true;
            }

            return false;
        });
    }
}
