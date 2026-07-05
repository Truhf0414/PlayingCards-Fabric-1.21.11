package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.init.ModEntityTypes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntitySeat extends Entity {
  private BlockPos sourceBlock;

  public EntitySeat(EntityType<? extends EntitySeat> type, Level world) {
    super(type, world);
  }

  public EntitySeat(Level world, BlockPos sourceBlock) {
    this(ModEntityTypes.SEAT, world);
    this.sourceBlock = sourceBlock;
    this.setPos(sourceBlock.getX() + 0.5F, sourceBlock.getY() + 0.3F, sourceBlock.getZ() + 0.5F);
  }

  private BlockPos getSourceBlock() {
    return this.sourceBlock;
  }

  public static void createSeat(Level world, BlockPos pos, Player player) {
    if (!world.isClientSide()) {
      List<EntitySeat> seats = world.getEntitiesOfClass(
        EntitySeat.class, new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1)
      );
      if (seats.isEmpty()) {
        EntitySeat seat = new EntitySeat(world, pos);
        world.addFreshEntity(seat);
        player.startRiding(seat);
      }
    }
  }

  protected void defineSynchedData(Builder builder) {
  }

  public void tick() {
    super.tick();
    if (this.sourceBlock == null) {
      this.sourceBlock = this.blockPosition();
    }

    if (!this.level().isClientSide() && (this.getPassengers().isEmpty() || this.level().getBlockState(this.sourceBlock).isAir())) {
      this.discard();
    }
  }

  // Upstream had no hurt override; implement abstract hurtServer as no-op.
  @Override
  public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
    return false;
  }

  protected void readAdditionalSaveData(ValueInput input) {
  }

  protected void addAdditionalSaveData(ValueOutput output) {
  }

  protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
    return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0.0, 0.175, 0.0);
  }
}
