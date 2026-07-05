package com.ombremoon.playingcards.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class CardHelper {
  public static final String[] CARD_SKIN_NAMES = new String[]{"card.skin.blue", "card.skin.red", "card.skin.black", "card.skin.pig"};

  public CardHelper() {
  }

  public static MutableComponent getCardName(int id) {
    String type = "card.ace";
    int typeID = id / 4 + 1;
    if (typeID > 1 && typeID < 11) {
      type = typeID + "";
    }

    if (typeID > 10) {
      type = "card.jack";
      if (typeID > 11) {
        type = "card.queen";
        if (typeID > 12) {
          type = "card.king";
        }
      }
    }

    String suite = "card.spades";
    int suiteID = id % 4;
    switch (suiteID) {
      case 1:
        suite = "card.clubs";
        break;
      case 2:
        suite = "card.diamonds";
        break;
      case 3:
        suite = "card.hearts";
    }

    return Component.translatable(type).append(" ").append(Component.translatable("card.of").append(" ").append(Component.translatable(suite)));
  }
}
