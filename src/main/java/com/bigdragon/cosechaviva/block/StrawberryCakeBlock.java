package com.bigdragon.cosechaviva.block;

import java.util.List;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import com.bigdragon.cosechaviva.registry.ModFoods;

/** Pastel de fresa: 7 rebanadas como el vanilla (mismos modelos); la última da Absorción I 3 s. */
public class StrawberryCakeBlock extends SliceableFoodBlock {
	public static final int SLICES = 7;
	public static final IntegerProperty BITES = BlockStateProperties.BITES;

	public StrawberryCakeBlock(BlockBehaviour.Properties properties) {
		super(properties, SLICES, 8.0);
	}

	@Override
	public IntegerProperty bites() {
		return BITES;
	}

	@Override
	protected int nutrition() {
		return ModFoods.CAKE_SLICE_NUTRITION;
	}

	@Override
	protected float saturation() {
		return ModFoods.CAKE_SLICE_SATURATION;
	}

	@Override
	protected List<MobEffectInstance> lastSliceEffects() {
		return ModFoods.cakeLastSliceEffects();
	}
}
