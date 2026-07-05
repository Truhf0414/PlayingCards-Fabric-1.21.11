package com.ombremoon.playingcards.tileentity.base;

import com.ombremoon.playingcards.util.Location;
import com.ombremoon.playingcards.util.UnitChatMessage;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityBase extends BlockEntity {
  public TileEntityBase(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
    super(pType, pPos, pBlockState);
  }

  protected UnitChatMessage getUnitName(Player player) {
    return new UnitChatMessage(this.getLocation().getBlock().getName().getString(), player);
  }

  public Location getLocation() {
    return new Location(this.level, this.worldPosition);
  }

  // 1.21.11: vanilla chunk-sync path. onDataPacket/handleUpdateTag/getPersistentData
  // were NeoForge-only extensions (zero upstream refs) and are dropped.
  @Nullable
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  public CompoundTag getUpdateTag(Provider lookupProvider) {
    return this.saveWithoutMetadata(lookupProvider);
  }
}
