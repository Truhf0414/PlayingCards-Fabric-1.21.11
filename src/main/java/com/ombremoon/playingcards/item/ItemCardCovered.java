package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.entity.EntityCard;
import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModItems;
import com.ombremoon.playingcards.item.base.ItemBase;
import com.ombremoon.playingcards.util.CardHelper;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;

public class ItemCardCovered extends ItemBase {
  public ItemCardCovered(Properties properties) {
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

  public void flipCard(ItemStack heldItem, LivingEntity entity) {
    if (entity instanceof Player player && heldItem.getItem() instanceof ItemCardCovered) {
      Item nextCard = ModItems.CARD;
      boolean covered = true;
      if (heldItem.get(ModDataComponents.COVERED) != null) {
        covered = (Boolean)heldItem.get(ModDataComponents.COVERED);
      }

      if (!covered) {
        nextCard = ModItems.CARD_COVERED;
      }

      ItemStack newCard = new ItemStack(nextCard);
      newCard.set(ModDataComponents.VALUE, (Byte)heldItem.get(ModDataComponents.VALUE));
      newCard.set(ModDataComponents.DECK_ID, (UUID)heldItem.get(ModDataComponents.DECK_ID));
      newCard.set(ModDataComponents.SKIN_ID, (Byte)heldItem.get(ModDataComponents.SKIN_ID));
      newCard.set(ModDataComponents.COVERED, !covered);
      player.setItemInHand(InteractionHand.MAIN_HAND, newCard);
    }
  }

  // 1.21.11: inventoryTick is server-only (ServerLevel) and slot is an EquipmentSlot,
  // not an int index — shrink the ticked stack directly instead of a slot lookup.
  public void inventoryTick(ItemStack pStack, ServerLevel pLevel, Entity pEntity, EquipmentSlot slot) {
    if (pLevel.getGameTime() % 60L == 0L && pEntity instanceof Player player) {
      BlockPos pos = player.blockPosition();
      UUID id = (UUID)pStack.get(ModDataComponents.DECK_ID);
      if (id != null) {
        if (id.getLeastSignificantBits() == 0L) {
          return;
        }

        List<EntityCardDeck> closeDecks = pLevel.getEntitiesOfClass(
          EntityCardDeck.class, new AABB(pos.getX() - 20, pos.getY() - 20, pos.getZ() - 20, pos.getX() + 20, pos.getY() + 20, pos.getZ() + 20)
        );
        boolean found = false;

        for (EntityCardDeck closeDeck : closeDecks) {
          if (closeDeck.getUUID().equals(id)) {
            found = true;
            break;
          }
        }

        if (!found) {
          pStack.shrink(1);
        }
      }
    }
  }

  public InteractionResult useOn(UseOnContext pContext) {
    Player player = pContext.getPlayer();
    if (player != null && !player.isCrouching()) {
      BlockPos pos = pContext.getClickedPos();
      List<EntityCardDeck> closeDecks = pContext.getLevel()
        .getEntitiesOfClass(EntityCardDeck.class, new AABB(pos.getX() - 8, pos.getY() - 8, pos.getZ() - 8, pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8));
      ItemStack stack = pContext.getItemInHand();
      UUID deckID = (UUID)stack.get(ModDataComponents.DECK_ID);
      if (deckID != null) {
        for (EntityCardDeck closeDeck : closeDecks) {
          if (closeDeck.getUUID().equals(deckID)) {
            Byte skinID = (Byte)stack.get(ModDataComponents.SKIN_ID);
            Boolean covered = (Boolean)stack.get(ModDataComponents.COVERED);
            EntityCard cardDeck = new EntityCard(
              pContext.getLevel(),
              pContext.getClickLocation(),
              pContext.getRotation(),
              skinID != null ? skinID : 0,
              deckID,
              covered != null ? covered : true,
              (Byte)pContext.getItemInHand().get(ModDataComponents.VALUE)
            );
            pContext.getLevel().addFreshEntity(cardDeck);
            pContext.getItemInHand().shrink(1);
            return InteractionResult.SUCCESS;
          }
        }
      }
    }

    return InteractionResult.PASS;
  }
}
