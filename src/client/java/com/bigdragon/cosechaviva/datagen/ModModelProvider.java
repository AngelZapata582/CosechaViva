package com.bigdragon.cosechaviva.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

import com.bigdragon.cosechaviva.block.TallCornBlock;
import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Estados de bloque, modelos y definiciones de ítem ({@code assets/cosechaviva/items/}). Cada cultivo usa el modelo
 * {@code crop} con una textura por etapa ({@code block/<cultivo>_stage<n>}); el arbusto de fresas, {@code cross}.
 * {@code createCropBlock} también registra el ítem plano de la semilla (el {@code asItem()} del cultivo). La propiedad
 * {@code wild} no cambia el aspecto, así que no entra en los estados.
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
		blocks.createCropBlock(ModBlocks.CHILI_CROP, BlockStateProperties.AGE_7, 0, 1, 2, 3, 4, 5, 6, 7);
		blocks.createCropBlock(ModBlocks.RICE_CROP, BlockStateProperties.AGE_7, 0, 1, 2, 3, 4, 5, 6, 7);
		blocks.createCropBlock(ModBlocks.BEAN_CROP, BlockStateProperties.AGE_7, 0, 1, 2, 3, 4, 5, 6, 7);
		createCorn(blocks);
	}

	/**
	 * Maíz: modelo {@code crop} por etapa y mitad. Texturas {@code corn_crop_stage<n>_bottom} (0–7) y
	 * {@code corn_crop_stage<n>_top} (4–7). Las combinaciones imposibles (mitad de arriba en 0–3) usan la de la 4.
	 */
	private void createCorn(BlockModelGenerators blocks) {
		blocks.registerSimpleFlatItemModel(ModItems.CORN_KERNELS);
		java.util.Map<String, net.minecraft.resources.Identifier> models = new java.util.HashMap<>();
		blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.CORN_CROP).with(
				PropertyDispatch.initial(BlockStateProperties.AGE_7, BlockStateProperties.DOUBLE_BLOCK_HALF).generate((age, half) -> {
					boolean upper = half == DoubleBlockHalf.UPPER;
					int stage = upper ? Math.max(age, TallCornBlock.TALL_AGE) : age;
					String suffix = "_stage" + stage + (upper ? "_top" : "_bottom");
					return BlockModelGenerators.plainVariant(models.computeIfAbsent(suffix, s -> blocks.createSuffixedVariant(ModBlocks.CORN_CROP, s,
							ModelTemplates.CROP, TextureMapping::crop)));
				})));
	}

	@Override
	public void generateItemModels(ItemModelGenerators items) {
		// Los ítems que plantan un bloque ya tienen modelo (lo crea el bloque); aquí van los demás.
		items.generateFlatItem(ModItems.TOMATO, ModelTemplates.FLAT_ITEM);
		items.generateFlatItem(ModItems.LETTUCE, ModelTemplates.FLAT_ITEM);
		items.generateFlatItem(ModItems.CORN, ModelTemplates.FLAT_ITEM);
		items.generateFlatItem(ModItems.CHILI, ModelTemplates.FLAT_ITEM);
		items.generateFlatItem(ModItems.RICE, ModelTemplates.FLAT_ITEM);
	}
}
