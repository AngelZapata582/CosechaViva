package com.bigdragon.cosechaviva.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

import com.bigdragon.cosechaviva.registry.ModBlocks;

/** Tags. Los convencionales {@code c:} (crops, seeds, foods) llegan en la fase 4. */
public final class ModTagProviders {
	private ModTagProviders() {
	}

	private static ResourceKey<Block> key(Block block) {
		return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
	}

	public static class Blocks extends FabricTagsProvider.BlockTagsProvider {
		public Blocks(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			// minecraft:crops: las abejas los polinizan, los mantienen la tierra de cultivo, etc.
			// El maíz no: abejas y aldeanos cambian la edad directamente y no sabrían crear la mitad de arriba.
			builder(BlockTags.CROPS).add(key(ModBlocks.TOMATO_CROP), key(ModBlocks.ONION_CROP), key(ModBlocks.LETTUCE_CROP),
					key(ModBlocks.CHILI_CROP), key(ModBlocks.RICE_CROP), key(ModBlocks.BEAN_CROP));
			// Las abejas también hacen crecer el arbusto de fresas, como el de bayas dulces.
			builder(BlockTags.BEE_GROWABLES).add(key(ModBlocks.STRAWBERRY_BUSH));
		}
	}
}
