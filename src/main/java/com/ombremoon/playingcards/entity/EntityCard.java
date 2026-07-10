package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.entity.base.EntityStacked;
import com.ombremoon.playingcards.init.ModDataComponents;
import com.ombremoon.playingcards.init.ModEntityDataSerializers;
import com.ombremoon.playingcards.init.ModEntityTypes;
import com.ombremoon.playingcards.init.ModItems;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.util.ChatHelper;
import com.ombremoon.playingcards.util.ItemHelper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityCard extends EntityStacked {
  private static final EntityDataAccessor<Float> ROTATION = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Byte> SKIN_ID = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.BYTE);
  private static final EntityDataAccessor<Optional<UUID>> DECK_UUID = SynchedEntityData.defineId(EntityCard.class, ModEntityDataSerializers.OPTIONAL_UUID);
  private static final EntityDataAccessor<Boolean> COVERED = SynchedEntityData.defineId(EntityCard.class, EntityDataSerializers.BOOLEAN);

  public EntityCard(EntityType<? extends EntityCard> type, Level world) {
    super(type, world);
  }

  public EntityCard(Level world, Vec3 position, float rotation, byte skinID, UUID deckUUID, boolean covered, byte firstCardID) {
    super(ModEntityTypes.CARD, world, position);
    this.createStack();
    this.addToTop(firstCardID);
    this.entityData.set(ROTATION, rotation);
    this.entityData.set(SKIN_ID, skinID);
    this.entityData.set(DECK_UUID, Optional.of(deckUUID));
    this.entityData.set(COVERED, covered);
  }

  public float getRotation() {
    return (Float)this.entityData.get(ROTATION);
  }

  public byte getSkinID() {
    return (Byte)this.entityData.get(SKIN_ID);
  }

  public UUID getDeckUUID() {
    return ((Optional)this.entityData.get(DECK_UUID)).isPresent() ? (UUID)((Optional)this.entityData.get(DECK_UUID)).get() : null;
  }

  public boolean isCover() {
    return (Boolean)this.entityData.get(COVERED);
  }

  private void takeCard(Player player) {
    ItemStack card = new ItemStack((ItemLike)ModItems.CARD);
    if ((Boolean)this.entityData.get(COVERED)) {
      card = new ItemStack((ItemLike)ModItems.CARD_COVERED);
    }

    card.set(ModDataComponents.VALUE, this.getTopStackID());
    card.set(ModDataComponents.DECK_ID, this.getDeckUUID());
    card.set(ModDataComponents.SKIN_ID, (Byte)this.entityData.get(SKIN_ID));
    card.set(ModDataComponents.COVERED, (Boolean)this.entityData.get(COVERED));
    if (!this.level().isClientSide()) {
      ItemHelper.spawnStackAtEntity(this.level(), player, card);
    }

    this.removeFromTop();
    if (this.getStackAmount() <= 0) {
      this.discard();
    }
  }

  @Override
  public void tick() {
    super.tick();
    if (this.level().getGameTime() % 20L == 0L) {
      BlockPos pos = this.blockPosition();
      List<EntityCardDeck> closeDecks = this.level()
        .getEntitiesOfClass(
          EntityCardDeck.class, new AABB(pos.getX() - 20, pos.getY() - 20, pos.getZ() - 20, pos.getX() + 20, pos.getY() + 20, pos.getZ() + 20)
        );
      boolean foundParentDeck = false;

      for (EntityCardDeck closeDeck : closeDecks) {
        if (this.getDeckUUID().equals(closeDeck.getUUID())) {
          foundParentDeck = true;
        }
      }

      if (!foundParentDeck) {
        this.discard();
      }
    }
  }

  public InteractionResult interact(Player pPlayer, InteractionHand pHand) {
    ItemStack stack = pPlayer.getItemInHand(pHand);
    if (stack.getItem() instanceof ItemCardCovered) {
      if (this.getStackAmount() < 52) {
        this.addToTop((Byte)stack.get(ModDataComponents.VALUE));
        stack.shrink(1);
      } else if (this.level().isClientSide()) {
        ChatHelper.printModMessage(ChatFormatting.RED, Component.translatable("message.stack_full"), pPlayer);
      }
    } else {
      this.takeCard(pPlayer);
    }

    return InteractionResult.SUCCESS;
  }

  // 1.21.11: hurt(DamageSource, float) is final; damage logic moves to the abstract
  // server-side hurtServer. Upstream body (flip covered state) is server semantics already.
  @Override
  public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
    this.entityData.set(COVERED, !(Boolean)this.entityData.get(COVERED));
    return true;
  }

  @Override
  public void moreData(Builder builder) {
    builder.define(ROTATION, 0.0F);
    builder.define(SKIN_ID, (byte)0);
    builder.define(DECK_UUID, Optional.empty());
    builder.define(COVERED, false);
  }

  @Override
  protected void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    this.entityData.set(ROTATION, input.getFloatOr("CardRotation", 0.0F));
    this.entityData.set(SKIN_ID, input.getByteOr("SkinID", (byte)0));
    this.entityData.set(DECK_UUID, input.read("DeckID", UUIDUtil.CODEC));
    this.entityData.set(COVERED, input.getBooleanOr("Covered", false));
  }

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    output.putFloat("CardRotation", (Float)this.entityData.get(ROTATION));
    output.putByte("SkinID", (Byte)this.entityData.get(SKIN_ID));
    output.storeNullable("DeckID", UUIDUtil.CODEC, this.getDeckUUID());
    output.putBoolean("Covered", (Boolean)this.entityData.get(COVERED));
  }
}
