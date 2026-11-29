package com.bigdragon.cosechaviva.block;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Base común de la pizza y el pastel de fresa: un bloque que se come por rebanadas con clic derecho, como el pastel
 * vanilla. Cada subclase da su propiedad de mordidas (0 … rebanadas − 1), la altura y lo que llena cada rebanada.
 * La propiedad tiene que ser estática en la subclase porque el estado se define antes de que existan sus campos.
 */
public abstract class SliceableFoodBlock extends Block {
	private final VoxelShape[] shapes;

	protected SliceableFoodBlock(BlockBehaviour.Properties properties, int slices, double height) {
		super(properties);
		this.shapes = new VoxelShape[slices];
		// Cada mordida quita una franja del lado oeste, como el pastel vanilla (que quita 2 píxeles de 14).
		double step = 14.0 / slices;
		for (int b = 0; b < slices; b++) {
			this.shapes[b] = Block.box(1 + Math.floor(b * step), 0.0, 1.0, 15.0, height, 15.0);
		}
		this.registerDefaultState(this.stateDefinition.any().setValue(bites(), 0));
	}

	/** Mordidas ya dadas: de 0 (entero) a {@code slices - 1} (queda una rebanada). */
	public abstract IntegerProperty bites();

	public int slices() {
		return shapes.length;
	}

	protected abstract int nutrition();

	protected abstract float saturation();

	/** Efectos al comer la última rebanada (por defecto ninguno). */
	protected List<MobEffectInstance> lastSliceEffects() {
		return List.of();
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return shapes[state.getValue(bites())];
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.isClientSide()) {
			if (eat(level, pos, state, player).consumesAction()) {
				return InteractionResult.SUCCESS;
			}
			if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
				return InteractionResult.CONSUME;
			}
		}
		return eat(level, pos, state, player);
	}

	protected InteractionResult eat(LevelAccessor level, BlockPos pos, BlockState state, Player player) {
		if (!player.canEat(false)) {
			return InteractionResult.PASS;
		}
		player.awardStat(Stats.EAT_CAKE_SLICE);
		player.getFoodData().eat(nutrition(), saturation());
		level.playSound(player, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
		int bites = state.getValue(bites());
		level.gameEvent(player, GameEvent.EAT, pos);
		if (bites < slices() - 1) {
			level.setBlock(pos, state.setValue(bites(), bites + 1), Block.UPDATE_ALL);
		} else {
			if (!level.isClientSide()) {
				for (MobEffectInstance effect : lastSliceEffects()) {
					player.addEffect(new MobEffectInstance(effect));
				}
			}
			level.removeBlock(pos, false);
			level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
			BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		return direction == Direction.DOWN && !state.canSurvive(level, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbourState, random);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isSolid();
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		// Como el pastel: más rebanadas, más señal (máx. 14).
		return (slices() - state.getValue(bites())) * 14 / slices();
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(bites());
	}
}
