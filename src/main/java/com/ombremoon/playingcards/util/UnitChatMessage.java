package com.ombremoon.playingcards.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class UnitChatMessage {
  private final String unitName;
  private final Entity[] players;

  public UnitChatMessage(String unitName, Entity... players) {
    this.unitName = unitName;
    this.players = players;
  }

  public void printMessage(ChatFormatting format, MutableComponent message) {
    // 1.21.11: Entity.sendSystemMessage removed; only ServerPlayer retains it.
    // 1.21.1 semantics were identical (Entity base was a no-op, ServerPlayer override sent).
    for (Entity player : this.players) {
      if (player instanceof ServerPlayer serverPlayer) {
        serverPlayer.sendSystemMessage(Component.literal("[").withStyle(ChatFormatting.WHITE).append(this.getUnitName().append("] ")).append(message.withStyle(format)));
      }
    }
  }

  private MutableComponent getUnitName() {
    return Component.translatable("unitname." + this.unitName);
  }
}
