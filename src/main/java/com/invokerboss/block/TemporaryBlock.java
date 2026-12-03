package com.invokerboss.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A block that only exists while {@link TempBlocks} tracks it. Unbreakable, no drops, not pushable;
 * a periodic scheduled tick removes it if its record is gone (defense in depth).
 */
public class TemporaryBlock extends TransparentBlock {
	private static final int CHECK_INTERVAL = 40;

	public TemporaryBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide()) level.scheduleTick(pos, this, CHECK_INTERVAL);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (TempBlocks.isTracked(level, pos)) {
			level.scheduleTick(pos, this, CHECK_INTERVAL);
		} else {
			level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
	}
}
