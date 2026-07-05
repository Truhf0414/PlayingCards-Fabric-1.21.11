package com.ombremoon.playingcards.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;

public class ChatHelper {
  public ChatHelper() {
  }

  public static void printModMessage(ChatFormatting format, MutableComponent component, Entity... players) {
    UnitChatMessage unitMessage = new UnitChatMessage("mod_name", players);
    unitMessage.printMessage(format, component);
  }
}
