package com.bigdragon.cosechaviva.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Arroz: cultivo de 8 etapas que solo crece con agua a 2 bloques o menos (en horizontal, a la altura del suelo o
 * de la planta), no basta con que la tierra de cultivo esté hidratada desde 4 bloques. El polvo de hueso sí
 * funciona sin agua, como en el resto de cultivos.
 */
public class RiceCropBlock extends ModCropBlock {
	public static final int WATER_RANGE = 2;

	public RiceCropBlock(Supplier<? extends ItemLike> seed, BlockBehaviour.Properties properties) {
		super(seed, properties);
	}

	public static boolean hasWaterNearby(BlockGetter level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-WATER_RANGE, -1, -WATER_RANGE), pos.offset(WATER_RANGE, 0, WATER_RANGE))) {
			if (level.getFluidState(p).is(FluidTags.WATER)) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (hasWaterNearby(level, pos)) {
			super.randomTick(state, level, pos, random);
		}
	}

	@Override
	public boolean placeWild(WorldGenLevel level, BlockPos pos) {
		return hasWaterNearby(level, pos) && super.placeWild(level, pos);
	}
}
