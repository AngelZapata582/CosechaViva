package com.bigdragon.cosechaviva.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Chile: cultivo normal de 8 etapas que crece un 20 % más rápido en biomas cálidos (temperatura base ≥
 * {@link #WARM_TEMPERATURE}: sabana, desierto, jungla, badlands...). Se consigue con un segundo intento de crecer
 * en el 20 % de los ticks aleatorios.
 */
public class ChiliCropBlock extends ModCropBlock {
	public static final float WARM_TEMPERATURE = 0.95F;
	public static final float WARM_BONUS = 0.2F;

	public ChiliCropBlock(Supplier<? extends ItemLike> seed, BlockBehaviour.Properties properties) {
		super(seed, properties);
	}

	public static boolean isWarm(ServerLevel level, BlockPos pos) {
		return level.getBiome(pos).value().getBaseTemperature() >= WARM_TEMPERATURE;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		super.randomTick(state, level, pos, random);
		if (isWarm(level, pos) && random.nextFloat() < WARM_BONUS) {
			BlockState now = level.getBlockState(pos);
			if (now.is(this) && !isMaxAge(now)) {
				super.randomTick(now, level, pos, random);
			}
		}
	}
}
