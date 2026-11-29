package com.bigdragon.cosechaviva.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import com.bigdragon.cosechaviva.block.RiceCropBlock;
import com.bigdragon.cosechaviva.block.WildPlant;

/**
 * Coloca una planta silvestre madura (un bloque que implemente {@link WildPlant}). Con {@code near_water}, solo si
 * hay agua a 2 bloques (tomates y chiles del desierto). El parche (cuántas y dónde) lo deciden los modificadores
 * de colocación del placed feature, como en los parches vanilla de 26.3.
 */
public record WildCropFeature(Block block, boolean nearWater) implements Feature {
	public static final MapCodec<WildCropFeature> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(WildCropFeature::block),
			Codec.BOOL.optionalFieldOf("near_water", false).forGetter(WildCropFeature::nearWater))
			.apply(i, WildCropFeature::new));

	@Override
	public MapCodec<WildCropFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		if (!(block instanceof WildPlant plant)) {
			return false;
		}
		if (nearWater && !RiceCropBlock.hasWaterNearby(level, origin)) {
			return false;
		}
		return plant.placeWild(level, origin);
	}
}
