package com.ombremoon.playingcards.entity;

import com.ombremoon.playingcards.init.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EntityDice extends net.minecraft.world.entity.Entity {
  public EntityDice(EntityType<? extends EntityDice> type, Level world) {
    super(type, world);
  }

  public EntityDice(Level world, Vec3 position, float rotation) {
    this(ModEntityTypes.DICE, world);
    this.setPos(position.x, position.y, position.z);
    this.setRot(rotation, 0.0F);
    float sin = Mth.sin(this.getYRot() * 0.017453292F - 11.0F);
    float cos = Mth.cos(this.getYRot() * 0.017453292F - 11.0F);
    this.setDeltaMovement(0.5 * cos, 0.2, 0.5 * sin);
  }

  public void tick() {
    super.tick();
    this.xo = this.blockPosition().getX();
    this.yo = this.blockPosition().getY();
    this.zo = this.blockPosition().getZ();
    Vec3 motion = this.getDeltaMovement();
    if (!this.isNoGravity()) {
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
    }

    if (this.level().isClientSide()) {
      this.noPhysics = false;
    }

    if (!this.onGround() || (this.tickCount + this.getId()) % 4 == 0) {
      this.move(MoverType.SELF, this.getDeltaMovement());
      float f = 0.98F;
      if (this.onGround()) {
        BlockPos pos = new BlockPos(this.blockPosition().getX(), (int)(this.blockPosition().getY() - 1.0), this.blockPosition().getZ());
        f = this.level().getBlockState(pos).getBlock().getFriction() * 0.98F;
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(f, 0.98, f));
      if (this.onGround()) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.5, 1.0));
      }
    }

    if (!this.level().isClientSide()) {
      double d0 = this.getDeltaMovement().subtract(motion).lengthSqr();
      if (d0 > 0.01) {
        this.hurtMarked = true;
      }
    }
  }

  // Upstream had no hurt override; Entity default was non-damageable for this
  // decorative entity. 1.21.11 hurtServer is abstract, so implement as no-op.
  @Override
  public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
    return false;
  }

  @Nullable
  public Component getCustomName() {
    return Component.literal("6");
  }

  public boolean shouldShowName() {
    return true;
  }

  public boolean isCustomNameVisible() {
    return true;
  }

  protected void addAdditionalSaveData(ValueOutput output) {
  }

  protected void readAdditionalSaveData(ValueInput input) {
  }

  protected void defineSynchedData(Builder builder) {
  }
}
