package com.bigdragon.cosechaviva.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Maíz de 2 bloques (sección 3.1). Etapas 0–3: solo la mitad inferior; 4–7: además una mitad superior con la misma
 * edad. Todo lo decide la mitad inferior (crece, recibe el tick aleatorio, tiene la loot table); la superior solo
 * existe mientras haya una inferior debajo. Romper cualquiera de las dos rompe la planta y suelta el loot una vez
 * (la loot table solo da algo con {@code half=lower}). El polvo de hueso sobre cualquiera de las dos hace crecer la
 * planta.
 */
public class TallCornBlock extends ModCropBlock {
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	/** Primera etapa con mitad superior. */
	public static final int TALL_AGE = 4;
	private static final VoxelShape[] LOWER = { Block.column(16.0, 0.0, 4.0), Block.column(16.0, 0.0, 7.0),
			Block.column(16.0, 0.0, 10.0), Block.column(16.0, 0.0, 13.0) };
	private static final VoxelShape LOWER_FULL = Block.column(16.0, 0.0, 16.0);
	private static final VoxelShape[] UPPER = { Block.column(16.0, 0.0, 4.0), Block.column(16.0, 0.0, 7.0),
			Block.column(16.0, 0.0, 10.0), Block.column(16.0, 0.0, 14.0) };

	public TallCornBlock(Supplier<? extends ItemLike> seed, BlockBehaviour.Properties properties) {
		super(seed, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
	}

	public static boolean isUpper(BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.UPPER;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int age = getAge(state);
		if (isUpper(state)) {
			return UPPER[Mth.clamp(age - TALL_AGE, 0, 3)];
		}
		return age >= TALL_AGE ? LOWER_FULL : LOWER[age];
	}

	// ---- Supervivencia ----

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		if (isUpper(state)) {
			BlockState below = level.getBlockState(pos.below());
			return below.is(this) && !isUpper(below);
		}
		return super.canSurvive(state, level, pos);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		if (isUpper(state) && direction == Direction.DOWN && !(neighbourState.is(this) && !isUpper(neighbourState))) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbourState, random);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		// Romper la mitad de arriba rompe la de abajo, que es la que suelta el loot.
		if (!level.isClientSide() && isUpper(state)) {
			BlockPos lower = pos.below();
			if (level.getBlockState(lower).is(this)) {
				level.destroyBlock(lower, !player.preventsBlockDrops(), player);
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	// ---- Crecimiento ----

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return !isUpper(state) && !isMaxAge(state);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getRawBrightness(pos, 0) < 9) {
			return;
		}
		int age = getAge(state);
		if (age < getMaxAge() && random.nextInt((int) (25.0F / getGrowthSpeed(this, level, pos)) + 1) == 0) {
			setAge(level, pos, state, age + 1);
		}
	}

	@Override
	public void growCrops(Level level, BlockPos pos, BlockState state) {
		BlockPos lower = isUpper(state) ? pos.below() : pos;
		BlockState lowerState = level.getBlockState(lower);
		if (!lowerState.is(this)) {
			return;
		}
		setAge(level, lower, lowerState, Math.min(getMaxAge(), getAge(lowerState) + getBonemealAgeIncrease(level)));
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		if (isUpper(state)) {
			BlockState below = level.getBlockState(pos.below());
			return below.is(this) && !isMaxAge(below) && canGrowTall(level, pos.below(), below);
		}
		return !isMaxAge(state) && canGrowTall(level, pos, state);
	}

	/** Para pasar de la etapa 3 a la 4 hace falta sitio arriba. */
	private boolean canGrowTall(LevelReader level, BlockPos lower, BlockState lowerState) {
		if (getAge(lowerState) >= TALL_AGE - 1) {
			BlockState above = level.getBlockState(lower.above());
			return above.is(this) || above.isAir() || above.canBeReplaced();
		}
		return true;
	}

	/** Pone la edad en la mitad inferior y crea, actualiza o quita la superior. */
	private void setAge(LevelAccessor level, BlockPos lower, BlockState lowerState, int age) {
		BlockPos upper = lower.above();
		if (age >= TALL_AGE) {
			BlockState above = level.getBlockState(upper);
			if (!above.is(this) && !(above.isAir() || above.canBeReplaced())) {
				age = TALL_AGE - 1; // sin sitio arriba no crece más
			}
		}
		BlockState newLower = lowerState.setValue(AGE, age);
		level.setBlock(lower, newLower, Block.UPDATE_CLIENTS);
		if (age >= TALL_AGE) {
			level.setBlock(upper, newLower.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
		}
	}

	// ---- Silvestre ----

	@Override
	public boolean placeWild(WorldGenLevel level, BlockPos pos) {
		BlockState lower = wildState();
		if (!WildPlant.canReplace(level.getBlockState(pos)) || !WildPlant.canReplace(level.getBlockState(pos.above()))
				|| !lower.canSurvive(level, pos)) {
			return false;
		}
		level.setBlock(pos, lower, Block.UPDATE_CLIENTS);
		level.setBlock(pos.above(), lower.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
		return true;
	}

	@Override
	protected long getSeed(BlockState state, BlockPos pos) {
		return Mth.getSeed(pos.getX(), pos.below(isUpper(state) ? 1 : 0).getY(), pos.getZ());
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, HALF, WILD);
	}
}
