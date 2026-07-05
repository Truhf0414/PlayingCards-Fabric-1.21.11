package com.ombremoon.playingcards.block;

import com.ombremoon.playingcards.block.base.BlockBase;
import com.ombremoon.playingcards.entity.EntitySeat;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlockBarStool extends BlockBase {
  public static final IntegerProperty FACING = IntegerProperty.create("facing", 0, 7);
  private static final VoxelShape AABB = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

  public BlockBarStool(Properties properties) {
    super(properties.sound(SoundType.WOOD).strength(1.0F).noOcclusion());
    this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, 0));
  }

  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
    EntitySeat.createSeat(level, pos, player);
    return InteractionResult.SUCCESS;
  }

  @Nullable
  public BlockState getStateForPlacement(BlockPlaceContext pContext) {
    return pContext.getPlayer() != null
      ? (BlockState)this.defaultBlockState().setValue(FACING, Mth.floor((pContext.getPlayer().getYRot() + 180.0F) * 8.0F / 360.0F + 0.5) & 7)
      : super.getStateForPlacement(pContext);
  }

  protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
    pBuilder.add(new Property[]{FACING});
  }

  public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return AABB;
  }

  public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return AABB;
  }

  // 1.21.11: propagatesSkylightDown drops the BlockGetter/BlockPos params (now context-free).
  public boolean propagatesSkylightDown(BlockState pState) {
    return true;
  }
}
