package com.ombremoon.playingcards.block.base;

import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public abstract class BlockContainerBase extends BaseEntityBlock {
  public BlockContainerBase(Properties properties) {
    super(properties);
  }

  public RenderShape getRenderShape(BlockState pState) {
    return RenderShape.MODEL;
  }
}
