package com.bigdragon.cosechaviva.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Un cultivo que puede aparecer silvestre (maduro) al generar el mundo. Lo usa {@code worldgen.WildCropFeature}.
 * Durante la generación no hay luz calculada todavía, así que cada bloque decide solo por el suelo.
 */
public interface WildPlant {
	/** Coloca la planta madura en {@code pos} si cabe y el suelo sirve. Devuelve si la colocó. */
	boolean placeWild(WorldGenLevel level, BlockPos pos);

	/**
	 * Si una planta silvestre puede ocupar este sitio: aire o vegetación reemplazable de un bloque (pasto corto,
	 * helecho), sin agua. Las plantas altas no, porque quedaría su mitad de arriba flotando.
	 */
	static boolean canReplace(BlockState state) {
		return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty() && !(state.getBlock() instanceof DoublePlantBlock));
	}
}
