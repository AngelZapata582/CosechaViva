package com.bigdragon.cosechaviva.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Cultivo de 8 etapas (0–7) como el trigo. Además del ítem que se recoge con el clic central (la semilla o, en los
 * que se plantan directamente, la propia cosecha; se pasa como {@link Supplier} porque el ítem se registra después),
 * añade {@link #WILD}: las plantas silvestres de la generación del mundo crecen fuera de la tierra de cultivo (pasto,
 * tierra, arena, barro) y ya salen maduras. Las que planta el jugador siempre son {@code wild=false}.
 */
public class ModCropBlock extends CropBlock implements WildPlant {
	public static final BooleanProperty WILD = BooleanProperty.create("wild");

	private final Supplier<? extends ItemLike> seed;

	public ModCropBlock(Supplier<? extends ItemLike> seed, BlockBehaviour.Properties properties) {
		super(properties);
		this.seed = seed;
		this.registerDefaultState(this.defaultBlockState().setValue(WILD, false));
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seed.get();
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		if (state.getValue(WILD)) {
			return isWildSoil(level.getBlockState(pos.below()));
		}
		return super.canSurvive(state, level, pos);
	}

	protected static boolean isWildSoil(BlockState below) {
		return below.is(BlockTags.SUPPORTS_VEGETATION) || below.is(BlockTags.SUPPORTS_CROPS) || below.is(BlockTags.SAND);
	}

	/** Estado silvestre maduro. */
	public BlockState wildState() {
		return this.getStateForAge(this.getMaxAge()).setValue(WILD, true);
	}

	@Override
	public boolean placeWild(WorldGenLevel level, BlockPos pos) {
		BlockState state = wildState();
		if (!WildPlant.canReplace(level.getBlockState(pos)) || !state.canSurvive(level, pos)) {
			return false;
		}
		level.setBlock(pos, state, Block.UPDATE_CLIENTS);
		return true;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, WILD);
	}
}
