package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.entity.EntityPokerChip;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModItems;
import com.ombremoon.playingcards.item.base.ItemBase;
import com.ombremoon.playingcards.tileentity.TileEntityPokerTable;
import com.ombremoon.playingcards.util.Location;
import com.ombremoon.playingcards.util.StringHelper;
import com.ombremoon.playingcards.util.UnitChatMessage;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ItemPokerChip extends ItemBase {
  private final byte chipID;
  private final int value;

  public ItemPokerChip(byte chipID, int value, Properties properties) {
    super(properties);
    this.chipID = chipID;
    this.value = value;
  }

  private UnitChatMessage getUnitMessage(Player... players) {
    return new UnitChatMessage("poker_chip", players);
  }

  public byte getChipID() {
    return this.chipID;
  }

  public static Item getPokerChip(byte pokerChipID) {
    switch (pokerChipID) {
      case 1:
        return ModItems.POKER_CHIP_RED;
      case 2:
        return ModItems.POKER_CHIP_BLUE;
      case 3:
        return ModItems.POKER_CHIP_GREEN;
      case 4:
        return ModItems.POKER_CHIP_BLACK;
      default:
        return ModItems.POKER_CHIP_WHITE;
    }
  }

  public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
    UUID ownerID = (UUID)stack.get(ModDataComponents.OWNER_ID);
    if (ownerID != null) {
      tooltipAdder.accept(Component.literal(ChatFormatting.GRAY + "Owner: " + ChatFormatting.GOLD + (String)stack.get(ModDataComponents.OWNER_NAME)));
    } else {
      tooltipAdder.accept(Component.literal(ChatFormatting.GRAY + "Owner: " + ChatFormatting.GOLD + "Not set"));
    }

    tooltipAdder.accept(Component.literal(ChatFormatting.GRAY + "Value (1): " + ChatFormatting.GOLD + this.value));
    if (stack.getCount() > 1) {
      tooltipAdder.accept(
        Component.literal(
          ChatFormatting.GRAY + "Value (" + stack.getCount() + "): " + ChatFormatting.GOLD + StringHelper.printCommas(this.value * stack.getCount())
        )
      );
    }
  }

  // 1.21.11: InteractionResultHolder removed; use returns InteractionResult. The held
  // stack is mutated in place (set components), so SUCCESS/FAIL alone is sufficient.
  public InteractionResult use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
    ItemStack heldItem = pPlayer.getItemInHand(pUsedHand);
    if (pPlayer.isCrouching()) {
      UnitChatMessage unitMessage = this.getUnitMessage(pPlayer);
      UUID ownerID = (UUID)heldItem.get(ModDataComponents.OWNER_ID);
      if (ownerID == null) {
        heldItem.set(ModDataComponents.OWNER_ID, pPlayer.getUUID());
        heldItem.set(ModDataComponents.OWNER_NAME, pPlayer.getDisplayName().getString());
        if (pLevel.isClientSide()) {
          unitMessage.printMessage(ChatFormatting.GREEN, Component.translatable("message.poker_chip_owner_set"));
        }
      } else if (pLevel.isClientSide()) {
        unitMessage.printMessage(ChatFormatting.RED, Component.translatable("message.poker_chip_owner_error"));
      }

      return InteractionResult.SUCCESS;
    } else {
      return InteractionResult.FAIL;
    }
  }

  public InteractionResult useOn(UseOnContext pContext) {
    Player player = pContext.getPlayer();
    if (player != null && !player.isCrouching()) {
      Level world = pContext.getLevel();
      ItemStack stack = pContext.getItemInHand();
      Location location = new Location(world, pContext.getClickedPos());
      UnitChatMessage unitMessage = this.getUnitMessage(player);
      UUID ownerID = (UUID)stack.get(ModDataComponents.OWNER_ID);
      if (ownerID != null) {
        String ownerName = (String)stack.get(ModDataComponents.OWNER_NAME);
        if (location.getBlockState().hasBlockEntity()
          && location.getTileEntity() instanceof TileEntityPokerTable pokerTable
          && !ownerID.equals(pokerTable.getOwnerID())) {
          if (world.isClientSide()) {
            unitMessage.printMessage(ChatFormatting.RED, Component.translatable("message.poker_chip_table_error"));
          }

          return InteractionResult.PASS;
        }

        EntityPokerChip chip = new EntityPokerChip(world, pContext.getClickLocation(), ownerID, ownerName, this.chipID);
        world.addFreshEntity(chip);
        pContext.getItemInHand().shrink(1);
      } else if (world.isClientSide()) {
        unitMessage.printMessage(ChatFormatting.RED, Component.translatable("message.poker_chip_owner_missing"));
      }

      return InteractionResult.SUCCESS;
    } else {
      return InteractionResult.PASS;
    }
  }
}
