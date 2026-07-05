package com.ombremoon.playingcards.tileentity;

import com.ombremoon.playingcards.init.ModBlockEntityTypes;
import com.ombremoon.playingcards.tileentity.base.TileEntityBase;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class TileEntityPokerTable extends TileEntityBase {
  private UUID ownerID;
  private String ownerName;

  public TileEntityPokerTable(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
    super(pType, pPos, pBlockState);
  }

  public TileEntityPokerTable(BlockPos pPos, BlockState pBlockState) {
    super(ModBlockEntityTypes.POKER_TABLE, pPos, pBlockState);
  }

  public void setOwner(Player player) {
    this.ownerID = player.getUUID();
    this.ownerName = player.getDisplayName().getString();
  }

  public UUID getOwnerID() {
    return this.ownerID;
  }

  // 1.21.11: CompoundTag NBT replaced by ValueInput/ValueOutput. OwnerID keeps the
  // vanilla UUID IntArray tag via UUIDUtil.CODEC; storeNullable/ifPresent guard the
  // unowned (null) edge that upstream's putUUID would have NPE'd on.
  @Override
  public void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    this.ownerID = input.read("OwnerID", UUIDUtil.CODEC).orElse(null);
    this.ownerName = input.getStringOr("OwnerName", null);
  }

  @Override
  public void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.storeNullable("OwnerID", UUIDUtil.CODEC, this.ownerID);
    if (this.ownerName != null) {
      output.putString("OwnerName", this.ownerName);
    }
  }
}
