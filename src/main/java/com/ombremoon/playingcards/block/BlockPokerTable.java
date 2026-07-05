package com.ombremoon.playingcards.block;

import com.mojang.serialization.MapCodec;
import com.ombremoon.playingcards.block.base.BlockContainerBase;
import com.ombremoon.playingcards.init.ModBlockEntityTypes;
import com.ombremoon.playingcards.tileentity.TileEntityPokerTable;
import com.ombremoon.playingcards.util.Location;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockPokerTable extends BlockContainerBase {
  public static final MapCodec<BlockPokerTable> CODEC = simpleCodec(BlockPokerTable::new);
  private static final BooleanProperty NORTH = BooleanProperty.create("north");
  private static final BooleanProperty EAST = BooleanProperty.create("east");
  private static final BooleanProperty SOUTH = BooleanProperty.create("south");
  private static final BooleanProperty WEST = BooleanProperty.create("west");
  private static final BooleanProperty NORTHWEST = BooleanProperty.create("northwest");
  private static final BooleanProperty NORTHEAST = BooleanProperty.create("northeast");
  private static final BooleanProperty SOUTHWEST = BooleanProperty.create("southwest");
  private static final BooleanProperty SOUTHEAST = BooleanProperty.create("southeast");
  private static final VoxelShape AABB = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);

  public BlockPokerTable(Properties properties) {
    super(properties);
    this.registerDefaultState(
      (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any())
                      .setValue(NORTH, false))
                    .setValue(EAST, false))
                  .setValue(SOUTH, false))
                .setValue(WEST, false))
              .setValue(NORTHWEST, false))
            .setValue(NORTHEAST, false))
          .setValue(SOUTHWEST, false))
        .setValue(SOUTHEAST, false)
    );
  }

  public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
    if (pPlacer instanceof Player player) {
      Location location = new Location(pLevel, pPos);
      if (location.getTileEntity() instanceof TileEntityPokerTable pokerTable) {
        pokerTable.setOwner(player);
      }
    }
  }

  private boolean canConnectTo(LevelReader world, BlockPos pos, int offX, int offZ) {
    BlockPos otherPos = pos.offset(offX, 0, offZ);
    Block otherBlock = world.getBlockState(otherPos).getBlock();
    return otherBlock instanceof BlockPokerTable;
  }

  @Nullable
  public BlockState getStateForPlacement(BlockPlaceContext pContext) {
    return this.getState(pContext.getLevel(), pContext.getClickedPos());
  }

  private BlockState getState(LevelReader world, BlockPos pos) {
    boolean north = this.canConnectTo(world, pos, 0, -1);
    boolean east = this.canConnectTo(world, pos, 1, 0);
    boolean south = this.canConnectTo(world, pos, 0, 1);
    boolean west = this.canConnectTo(world, pos, -1, 0);
    boolean northwest = this.canConnectTo(world, pos, -1, -1);
    boolean northeast = this.canConnectTo(world, pos, 1, -1);
    boolean southwest = this.canConnectTo(world, pos, -1, 1);
    boolean southeast = this.canConnectTo(world, pos, 1, 1);
    return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState()
                    .setValue(NORTH, north))
                  .setValue(EAST, east))
                .setValue(SOUTH, south))
              .setValue(WEST, west))
            .setValue(NORTHWEST, northwest))
          .setValue(NORTHEAST, northeast))
        .setValue(SOUTHWEST, southwest))
      .setValue(SOUTHEAST, southeast);
  }

  // 1.21.11: updateShape gained ScheduledTickAccess + RandomSource and reordered params.
  protected BlockState updateShape(
    BlockState pState,
    LevelReader pLevel,
    ScheduledTickAccess pScheduledTickAccess,
    BlockPos pCurrentPos,
    Direction pDirection,
    BlockPos pNeighborPos,
    BlockState pNeighborState,
    RandomSource pRandom
  ) {
    return this.getState(pLevel, pCurrentPos);
  }

  protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
    pBuilder.add(new Property[]{NORTH, SOUTH, EAST, WEST, NORTHWEST, NORTHEAST, SOUTHWEST, SOUTHEAST});
  }

  public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return AABB;
  }

  public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return AABB;
  }

  public boolean propagatesSkylightDown(BlockState pState) {
    return true;
  }

  @Nullable
  public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
    return ModBlockEntityTypes.POKER_TABLE.create(blockPos, blockState);
  }

  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }
}
