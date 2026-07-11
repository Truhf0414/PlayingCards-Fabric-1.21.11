package com.ombremoon.playingcards.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class UnitChatMessage {
  private final String unitName;
  private final Entity[] players;

  public UnitChatMessage(String unitName, Entity... players) {
    this.unitName = unitName;
    this.players = players;
  }

  public void printMessage(ChatFormatting format, MutableComponent message) {
    // 1.21.11: these mod chat prompts are all emitted from client-side (isClientSide) branches,
    // targeting the LocalPlayer. Entity.sendSystemMessage was removed; filtering to ServerPlayer
    // (which a client LocalPlayer never matches) silently dropped every message. Player.displayClientMessage
    // is overridden by LocalPlayer to render in the client chat.
    for (Entity player : this.players) {
      if (player instanceof Player p) {
        p.displayClientMessage(Component.literal("[").withStyle(ChatFormatting.WHITE).append(this.getUnitName().append("] ")).append(message.withStyle(format)), false);
      }
    }
  }

  private MutableComponent getUnitName() {
    return Component.translatable("unitname." + this.unitName);
  }
}
