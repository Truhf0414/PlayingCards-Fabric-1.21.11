package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModEntityTypes;
import com.ombremoon.playingcards.init.ModItems;
import com.ombremoon.playingcards.util.ChatHelper;
import com.ombremoon.playingcards.util.ItemHelper;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class EntityCardDeck extends EntityStacked {
  private static final EntityDataAccessor<Float> ROTATION = SynchedEntityData.defineId(EntityCardDeck.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Byte> SKIN_ID = SynchedEntityData.defineId(EntityCardDeck.class, EntityDataSerializers.BYTE);

  public EntityCardDeck(EntityType<? extends EntityCardDeck> type, Level world) {
    super(type, world);
  }

  public EntityCardDeck(Level world, Vec3 position, float rotation, byte skinID) {
    super(ModEntityTypes.CARD_DECK, world, position);
    this.createAndFillDeck();
    this.shuffleStack();
    this.entityData.set(ROTATION, rotation);
    this.entityData.set(SKIN_ID, skinID);
  }

  public float getRotation() {
    return (Float)this.entityData.get(ROTATION);
  }

  public byte getSkinID() {
    return (Byte)this.entityData.get(SKIN_ID);
  }

  private void createAndFillDeck() {
    Byte[] newStack = new Byte[52];

    for (byte index = 0; index < 52; index++) {
      newStack[index] = index;
    }

    this.entityData.set(STACK, newStack);
  }

  public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
    if (pHand == InteractionHand.MAIN_HAND) {
      if (this.getStackAmount() > 0) {
        byte cardID = this.getTopStackID();
        ItemStack card = new ItemStack((ItemLike)ModItems.CARD_COVERED);
        card.set(ModDataComponents.VALUE, cardID);
        card.set(ModDataComponents.DECK_ID, this.getUUID());
        card.set(ModDataComponents.SKIN_ID, (Byte)this.entityData.get(SKIN_ID));
        card.set(ModDataComponents.COVERED, true);
        if (!this.level().isClientSide()) {
          ItemHelper.spawnStackAtEntity(this.level(), pPlayer, card);
        }

        this.removeFromTop();
        return pPlayer.getMainHandItem().isEmpty() ? InteractionResult.SUCCESS : InteractionResult.FAIL;
      }

      if (this.level().isClientSide()) {
        ChatHelper.printModMessage(ChatFormatting.RED, Component.translatable("message.stack_empty"), pPlayer);
      }
    }

    return InteractionResult.FAIL;
  }

  @Override
  public boolean hurtServer(ServerLevel level, DamageSource pSource, float pAmount) {
    if (pSource.getDirectEntity() instanceof Player player) {
      if (player.isCrouching()) {
        ItemStack deck = new ItemStack((ItemLike)ModItems.CARD_DECK);
        deck.set(ModDataComponents.SKIN_ID, (Byte)this.entityData.get(SKIN_ID));
        ItemHelper.spawnStackAtEntity(this.level(), player, deck);
        this.discard();
      } else {
        this.shuffleStack();
        if (this.level().isClientSide()) {
          ChatHelper.printModMessage(ChatFormatting.GREEN, Component.translatable("message.stack_shuffled"), player);
        }
      }

      return true;
    } else {
      return false;
    }
  }

  @Override
  public void moreData(Builder builder) {
    builder.define(ROTATION, 0.0F);
    builder.define(SKIN_ID, (byte)0);
  }

  @Override
  protected void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    this.entityData.set(ROTATION, input.getFloatOr("CardRotation", 0.0F));
    this.entityData.set(SKIN_ID, input.getByteOr("SkinID", (byte)0));
  }

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    output.putFloat("CardRotation", (Float)this.entityData.get(ROTATION));
    output.putByte("SkinID", (Byte)this.entityData.get(SKIN_ID));
  }
}
