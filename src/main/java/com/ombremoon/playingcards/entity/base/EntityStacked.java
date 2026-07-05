package com.ombremoon.playingcards.entity.base;

import com.mojang.serialization.Codec;
import com.ombremoon.playingcards.init.ModEntityDataSerializers;
import com.ombremoon.playingcards.util.ArrayHelper;
import java.nio.ByteBuffer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class EntityStacked extends Entity {
  public static final byte MAX_STACK_SIZE = 52;
  protected static final EntityDataAccessor<Byte[]> STACK = SynchedEntityData.defineId(EntityStacked.class, ModEntityDataSerializers.STACK);

  public EntityStacked(EntityType<? extends EntityStacked> type, Level world) {
    super(type, world);
  }

  public EntityStacked(EntityType<? extends EntityStacked> type, Level world, Vec3 position) {
    this(type, world);
    this.setPos(position.x, position.y, position.z);
    this.setRot(0.0F, 0.0F);
  }

  public int getStackAmount() {
    return ((Byte[])this.entityData.get(STACK)).length;
  }

  public byte getTopStackID() {
    return this.getIDAt(this.getStackAmount() - 1);
  }

  public byte getIDAt(int index) {
    return index >= 0 && index < this.getStackAmount() ? ((Byte[])this.entityData.get(STACK))[index] : 0;
  }

  public void removeFromTop() {
    Byte[] newStack = new Byte[this.getStackAmount() - 1];

    for (int index = 0; index < newStack.length; index++) {
      newStack[index] = ((Byte[])this.entityData.get(STACK))[index];
    }

    this.entityData.set(STACK, newStack);
  }

  public void addToTop(byte id) {
    Byte[] newStack = new Byte[this.getStackAmount() + 1];

    for (int index = 0; index < this.getStackAmount(); index++) {
      newStack[index] = ((Byte[])this.entityData.get(STACK))[index];
    }

    newStack[newStack.length - 1] = id;
    this.entityData.set(STACK, newStack);
  }

  public void createStack() {
    Byte[] newStack = new Byte[0];
    this.entityData.set(STACK, newStack);
  }

  public void shuffleStack() {
    Byte[] newStack = new Byte[this.getStackAmount()];

    for (int index = 0; index < this.getStackAmount(); index++) {
      newStack[index] = ((Byte[])this.entityData.get(STACK))[index];
    }

    ArrayHelper.shuffle(newStack);
    this.entityData.set(STACK, newStack);
  }

  public void tick() {
    super.tick();
    if (this.level().isClientSide()) {
      this.noPhysics = false;
    } else {
      this.noPhysics = !this.level().noCollision(this);
      if (this.noPhysics) {
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.02, 0.0));
      } else {
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
      }
    }

    this.move(MoverType.SELF, this.getDeltaMovement());
    Vec3 pos = this.position();
    double size = 0.2;
    double addAmount = 0.0045;
    this.setBoundingBox(new AABB(pos.x - size, pos.y, pos.z - size, pos.x + size, pos.y + 0.03 + addAmount * this.getStackAmount(), pos.z + size));
  }

  public abstract void moreData(Builder var1);

  protected void defineSynchedData(Builder builder) {
    builder.define(STACK, new Byte[0]);
    this.moreData(builder);
  }

  // 1.21.11: CompoundTag NBT accessors replaced by ValueInput/ValueOutput.
  // "Stack" stays a ByteArrayTag (save-compat with upstream putByteArray) via
  // Codec.BYTE_BUFFER, which NbtOps encodes to/decodes from a byte array.
  protected void readAdditionalSaveData(ValueInput input) {
    byte[] bytes = input.read("Stack", Codec.BYTE_BUFFER).map(buf -> {
      byte[] arr = new byte[buf.remaining()];
      buf.get(arr);
      return arr;
    }).orElse(new byte[0]);
    this.entityData.set(STACK, ArrayHelper.toObject(bytes));
  }

  protected void addAdditionalSaveData(ValueOutput output) {
    output.store("Stack", Codec.BYTE_BUFFER, ByteBuffer.wrap(ArrayHelper.toPrimitive((Byte[])this.entityData.get(STACK))));
  }

  public boolean isPickable() {
    return true;
  }
}
