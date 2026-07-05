package com.ombremoon.playingcards.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class Location {
  public final Level world;
  public final int x;
  public final int y;
  public final int z;
  private final BlockPos blockPos;

  public Location(Level world, BlockPos pos) {
    this(world, pos.getX(), pos.getY(), pos.getZ());
  }

  public Location(Level world, int x, int y, int z) {
    this.world = world;
    this.x = x;
    this.y = y;
    this.z = z;
    this.blockPos = new BlockPos(x, y, z);
  }

  public Location(BlockEntity tileEntity) {
    this(tileEntity.getLevel(), tileEntity.getBlockPos().getX(), tileEntity.getBlockPos().getY(), tileEntity.getBlockPos().getZ());
  }

  public Location(Entity entity) {
    this(entity.level(), entity.getBlockX(), entity.getBlockY(), entity.getBlockZ());
  }

  public BlockPos getBlockPos() {
    return this.blockPos;
  }

  public BlockState getBlockState() {
    return this.getBlockPos() == null ? null : this.world.getBlockState(this.getBlockPos());
  }

  public Block getBlock() {
    return this.getBlockState() == null ? null : this.getBlockState().getBlock();
  }

  public BlockEntity getTileEntity() {
    return this.world.getBlockEntity(this.getBlockPos());
  }

  @Override
  public boolean equals(Object obj) {
    return !(obj instanceof Location newLoc) ? super.equals(obj) : this.world == newLoc.world && this.x == newLoc.x && this.y == newLoc.y && this.z == newLoc.z;
  }

  @Override
  public String toString() {
    return "[" + this.x + ", " + this.y + ", " + this.z + "]";
  }
}
