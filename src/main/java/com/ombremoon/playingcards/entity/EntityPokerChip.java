package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModEntityDataSerializers;
import com.ombremoon.playingcards.init.ModEntityTypes;
import com.ombremoon.playingcards.init.ModItems;
import com.ombremoon.playingcards.item.ItemPokerChip;
import com.ombremoon.playingcards.util.ChatHelper;
import com.ombremoon.playingcards.util.ItemHelper;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityPokerChip extends EntityStacked {
  private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(EntityPokerChip.class, ModEntityDataSerializers.OPTIONAL_UUID);
  private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(EntityPokerChip.class, EntityDataSerializers.STRING);

  public EntityPokerChip(EntityType<? extends EntityPokerChip> type, Level world) {
    super(type, world);
  }

  public EntityPokerChip(Level world, Vec3 position, UUID ownerID, String ownerName, byte firstChipID) {
    super(ModEntityTypes.POKER_CHIP, world, position);
    this.createStack();
    this.addToTop(firstChipID);
    this.entityData.set(OWNER_UUID, Optional.of(ownerID));
    this.entityData.set(OWNER_NAME, ownerName);
  }

  public UUID getOwnerUUID() {
    return ((Optional)this.entityData.get(OWNER_UUID)).isPresent() ? (UUID)((Optional)this.entityData.get(OWNER_UUID)).get() : null;
  }

  private void takeChip(Player player) {
    byte chipID = this.getTopStackID();
    if (!this.level().isClientSide()) {
      this.spawnChip(player, ItemPokerChip.getPokerChip(chipID), 1);
    }

    this.removeFromTop();
    if (this.getStackAmount() <= 0) {
      this.discard();
    }
  }

  public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
    ItemStack stack = pPlayer.getItemInHand(pHand);
    if (stack.getItem() instanceof ItemPokerChip) {
      UUID ownerID = (UUID)stack.get(ModDataComponents.OWNER_ID);
      if (ownerID != null) {
        if (ownerID.equals(this.getOwnerUUID())) {
          if (pPlayer.isCrouching()) {
            while (this.getStackAmount() < 52 && stack.getCount() > 0) {
              ItemPokerChip chip = (ItemPokerChip)stack.getItem();
              this.addToTop(chip.getChipID());
              stack.shrink(1);
            }
          } else if (this.getStackAmount() < 52) {
            ItemPokerChip chip = (ItemPokerChip)stack.getItem();
            this.addToTop(chip.getChipID());
            stack.shrink(1);
          } else if (this.level().isClientSide()) {
            ChatHelper.printModMessage(ChatFormatting.RED, Component.translatable("message.stack_full"), pPlayer);
          }
        } else if (this.level().isClientSide()) {
          ChatHelper.printModMessage(ChatFormatting.RED, Component.translatable("message.stack_owner_error"), pPlayer);
        }
      }
    } else {
      this.takeChip(pPlayer);
    }

    return InteractionResult.SUCCESS;
  }

  @Override
  public boolean hurtServer(ServerLevel level, DamageSource pSource, float pAmount) {
    if (pSource.getDirectEntity() instanceof Player player) {
      int whiteAmount = 0;
      int redAmount = 0;
      int blueAmount = 0;
      int greenAmount = 0;
      int blackAmount = 0;

      for (int i = 0; i < ((Byte[])this.entityData.get(STACK)).length; i++) {
        byte chipID = this.getIDAt(i);
        if (chipID == 0) {
          whiteAmount++;
        }

        if (chipID == 1) {
          redAmount++;
        }

        if (chipID == 2) {
          blueAmount++;
        }

        if (chipID == 3) {
          greenAmount++;
        }

        if (chipID == 4) {
          blackAmount++;
        }
      }

      if (whiteAmount > 0) {
        this.spawnChip(player, ModItems.POKER_CHIP_WHITE, whiteAmount);
      }

      if (redAmount > 0) {
        this.spawnChip(player, ModItems.POKER_CHIP_RED, redAmount);
      }

      if (blueAmount > 0) {
        this.spawnChip(player, ModItems.POKER_CHIP_BLUE, blueAmount);
      }

      if (greenAmount > 0) {
        this.spawnChip(player, ModItems.POKER_CHIP_GREEN, greenAmount);
      }

      if (blackAmount > 0) {
        this.spawnChip(player, ModItems.POKER_CHIP_BLACK, blackAmount);
      }

      this.discard();
      return false;
    } else {
      return true;
    }
  }

  private void spawnChip(Player player, Item item, int amount) {
    if (!this.level().isClientSide()) {
      ItemStack chip = new ItemStack(item, amount);
      chip.set(ModDataComponents.OWNER_ID, this.getOwnerUUID());
      chip.set(ModDataComponents.OWNER_NAME, (String)this.entityData.get(OWNER_NAME));
      ItemHelper.spawnStackAtEntity(this.level(), player, chip);
    }
  }

  @Override
  public void tick() {
    super.tick();
    Vec3 pos = this.position();
    double size = 0.1;
    double addAmount = 0.01575;
    this.setBoundingBox(new AABB(pos.x - size, pos.y, pos.z - size, pos.x + size, pos.y + 0.02 + addAmount * this.getStackAmount(), pos.z + size));
  }

  @Override
  public void moreData(Builder builder) {
    builder.define(OWNER_UUID, Optional.empty());
    builder.define(OWNER_NAME, "");
  }

  @Override
  protected void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    this.entityData.set(OWNER_UUID, input.read("OwnerID", UUIDUtil.CODEC));
    this.entityData.set(OWNER_NAME, input.getStringOr("OwnerName", ""));
  }

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    output.storeNullable("OwnerID", UUIDUtil.CODEC, this.getOwnerUUID());
    output.putString("OwnerName", (String)this.entityData.get(OWNER_NAME));
  }
}
