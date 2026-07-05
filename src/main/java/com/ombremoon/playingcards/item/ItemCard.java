package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.util.CardHelper;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;

public class ItemCard extends ItemCardCovered {
  public ItemCard(Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
    tooltipAdder.accept(CardHelper.getCardName((Byte)stack.get(ModDataComponents.VALUE)).withStyle(ChatFormatting.GOLD));
    super.appendHoverText(stack, context, display, tooltipAdder, tooltipFlag);
  }
}
