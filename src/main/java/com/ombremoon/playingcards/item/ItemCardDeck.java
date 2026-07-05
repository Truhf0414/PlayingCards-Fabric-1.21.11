package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.item.base.ItemBase;
import com.ombremoon.playingcards.util.CardHelper;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ItemCardDeck extends ItemBase {
  public ItemCardDeck(Properties properties) {
    super(properties.stacksTo(1));
  }

  public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
    Byte skinID = (Byte)stack.get(ModDataComponents.SKIN_ID);
    tooltipAdder.accept(
      Component.translatable("lore.cover")
        .append(" ")
        .withStyle(ChatFormatting.GRAY)
        .append(Component.translatable(CardHelper.CARD_SKIN_NAMES[skinID != null ? skinID : 0]).withStyle(ChatFormatting.AQUA))
    );
  }

  public void fillItemGroup(Output output) {
    for (byte colorID = 0; colorID < CardHelper.CARD_SKIN_NAMES.length; colorID++) {
      ItemStack stack = new ItemStack(this);
      stack.set(ModDataComponents.SKIN_ID, colorID);
      output.accept(stack);
    }
  }

  public InteractionResult useOn(UseOnContext pContext) {
    Level world = pContext.getLevel();
    if (!world.isClientSide()) {
      Byte skinID = (Byte)pContext.getItemInHand().get(ModDataComponents.SKIN_ID);
      EntityCardDeck cardDeck = new EntityCardDeck(world, pContext.getClickLocation(), pContext.getRotation(), skinID != null ? skinID : 0);
      world.addFreshEntity(cardDeck);
      pContext.getItemInHand().shrink(1);
      return InteractionResult.SUCCESS;
    } else {
      return InteractionResult.CONSUME;
    }
  }
}
