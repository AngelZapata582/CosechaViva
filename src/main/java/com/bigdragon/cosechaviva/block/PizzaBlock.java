package com.bigdragon.cosechaviva.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import com.bigdragon.cosechaviva.registry.ModFoods;

/** Pizza: 6 rebanadas, 3 píxeles de alto. */
public class PizzaBlock extends SliceableFoodBlock {
	public static final int SLICES = 6;
	public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, SLICES - 1);

	public PizzaBlock(BlockBehaviour.Properties properties) {
		super(properties, SLICES, 3.0);
	}

	@Override
	public IntegerProperty bites() {
		return BITES;
	}

	@Override
	protected int nutrition() {
		return ModFoods.PIZZA_SLICE_NUTRITION;
	}

	@Override
	protected float saturation() {
		return ModFoods.PIZZA_SLICE_SATURATION;
	}
}
