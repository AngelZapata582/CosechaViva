package com.bigdragon.cosechaviva.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Estados de bloque, modelos y definiciones de ítem ({@code assets/cosechaviva/items/}). Cada cultivo usa el modelo
 * {@code crop} con una textura por etapa ({@code block/<cultivo>_stage<n>}); el arbusto de fresas, {@code cross}.
 * {@code createCropBlock} también registra el ítem plano de la semilla (el {@code asItem()} del cultivo).
 */
public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blocks) {
		blocks.createCropBlock(ModBlocks.TOMATO_CROP, BlockStateProperties.AGE_7, 0, 1, 2, 3, 4, 5, 6, 7);
		blocks.createCropBlock(ModBlocks.ONION_CROP, BlockStateProperties.AGE_3, 0, 1, 2, 3);
		blocks.createCropBlock(ModBlocks.LETTUCE_CROP, BlockStateProperties.AGE_3, 0, 1, 2, 3);
		blocks.createCrossBlock(ModBlocks.STRAWBERRY_BUSH, BlockModelGenerators.PlantType.NOT_TINTED, BlockStateProperties.AGE_3, 0, 1, 2, 3);
	}

	@Override
	public void generateItemModels(ItemModelGenerators items) {
		// Los ítems que plantan un bloque ya tienen modelo (lo crea el bloque); aquí van los demás.
		items.generateFlatItem(ModItems.TOMATO, ModelTemplates.FLAT_ITEM);
		items.generateFlatItem(ModItems.LETTUCE, ModelTemplates.FLAT_ITEM);
	}
}
