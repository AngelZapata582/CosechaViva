package com.bigdragon.cosechaviva.registry;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;

import com.bigdragon.cosechaviva.CosechaViva;
import com.bigdragon.cosechaviva.worldgen.WildCropFeature;

/**
 * Cultivos silvestres (sección 3.2): parches pequeños de plantas maduras. Cada parche es un feature
 * {@code cosechaviva:wild_crop} y un placed feature; los JSON los escribe el datagen a partir de {@link #PATCHES}
 * ({@link #bootstrapFeatures} y {@link #bootstrapPlaced}) y aquí se añaden a los biomas con la Biome Modification API.
 */
public final class ModWorldgen {
	/**
	 * Un parche: qué planta, en qué biomas, cada cuántos chunks de media ({@code rarity}) y si necesita agua cerca.
	 * Con {@link #TRIES} intentos en un triángulo de 3 bloques salen unas 3–6 plantas.
	 */
	public record Patch(String name, Block block, int rarity, boolean nearWater, List<ResourceKey<Biome>> biomes) {
		public ResourceKey<Feature> featureKey() {
			return ResourceKey.create(Registries.FEATURE, CosechaViva.id(name));
		}

		public ResourceKey<PlacedFeature> placedKey() {
			return ResourceKey.create(Registries.PLACED_FEATURE, CosechaViva.id(name));
		}
	}

	public static final int TRIES = 16;

	public static final List<Patch> PATCHES = new ArrayList<>();

	static {
		patch("wild_tomato", ModBlocks.TOMATO_CROP, 16, false, Biomes.SAVANNA, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE);
		patch("wild_tomato_desert", ModBlocks.TOMATO_CROP, 8, true, Biomes.DESERT);
		patch("wild_chili", ModBlocks.CHILI_CROP, 16, false, Biomes.SAVANNA, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE);
		patch("wild_chili_desert", ModBlocks.CHILI_CROP, 8, true, Biomes.DESERT);
		patch("wild_corn", ModBlocks.CORN_CROP, 16, false, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA);
		patch("wild_beans", ModBlocks.BEAN_CROP, 16, false, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA);
		patch("wild_rice", ModBlocks.RICE_CROP, 3, true, Biomes.SWAMP, Biomes.RIVER);
		patch("wild_onion", ModBlocks.ONION_CROP, 16, false, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST);
		patch("wild_lettuce", ModBlocks.LETTUCE_CROP, 16, false, Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST);
		patch("wild_strawberries", ModBlocks.STRAWBERRY_BUSH, 16, false, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.TAIGA);
	}

	@SafeVarargs
	private static void patch(String name, Block block, int rarity, boolean nearWater, ResourceKey<Biome>... biomes) {
		PATCHES.add(new Patch(name, block, rarity, nearWater, List.of(biomes)));
	}

	private ModWorldgen() {
	}

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, CosechaViva.id("wild_crop"), WildCropFeature.CODEC);
		for (Patch patch : PATCHES) {
			BiomeModifications.addFeature(BiomeSelectors.includeByKey(patch.biomes()), GenerationStep.Decoration.VEGETAL_DECORATION,
					patch.placedKey());
		}
	}

	// ---- Datagen ----

	public static void bootstrapFeatures(BootstrapContext<Feature> context) {
		for (Patch patch : PATCHES) {
			context.register(patch.featureKey(), new WildCropFeature(patch.block(), patch.nearWater()));
		}
	}

	public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
		HolderGetter<Feature> features = context.lookup(Registries.FEATURE);
		for (Patch patch : PATCHES) {
			PlacementUtils.register(context, patch.placedKey(), features.getOrThrow(patch.featureKey()),
					RarityFilter.onAverageOnceEvery(patch.rarity()),
					InSquarePlacement.spread(),
					PlacementUtils.HEIGHTMAP_NO_LEAVES, // en la jungla, el suelo bajo los árboles
					BiomeFilter.biome(),
					CountPlacement.of(TRIES),
					OffsetPlacement.ofTriangle(3, 1));
		}
	}
}
