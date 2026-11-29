package com.bigdragon.cosechaviva.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import com.bigdragon.cosechaviva.CosechaViva;
import com.bigdragon.cosechaviva.block.ModCropBlock;
import com.bigdragon.cosechaviva.block.RiceCropBlock;
import com.bigdragon.cosechaviva.block.ShortCropBlock;
import com.bigdragon.cosechaviva.block.StrawberryBushBlock;
import com.bigdragon.cosechaviva.block.TallCornBlock;

public final class ModBlocks {
	// ---- Fase 1 ----
	public static final Block TOMATO_CROP = register("tomato_crop", p -> new ModCropBlock(() -> ModItems.TOMATO_SEEDS, p), crop());
	public static final Block ONION_CROP = register("onion_crop", p -> new ShortCropBlock(() -> ModItems.ONION, p), crop());
	public static final Block LETTUCE_CROP = register("lettuce_crop", p -> new ShortCropBlock(() -> ModItems.LETTUCE_SEEDS, p), crop());
	public static final Block STRAWBERRY_BUSH = register("strawberry_bush", StrawberryBushBlock::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.PLANT).randomTicks().noCollision().sound(SoundType.SWEET_BERRY_BUSH).pushReaction(PushReaction.POPPED));

	// ---- Fase 2 ----
	/** Maíz de 2 bloques de alto (ver TallCornBlock). */
	public static final Block CORN_CROP = register("corn_crop", p -> new TallCornBlock(() -> ModItems.CORN_KERNELS, p), crop());
	/** Chile: 20 % más rápido en biomas cálidos (ver ChiliCropBlock). */
	public static final Block CHILI_CROP = register("chili_crop", p -> new com.bigdragon.cosechaviva.block.ChiliCropBlock(() -> ModItems.CHILI_SEEDS, p), crop());
	/** Arroz: solo crece con agua a 2 bloques o menos (ver RiceCropBlock). */
	public static final Block RICE_CROP = register("rice_crop", p -> new RiceCropBlock(() -> ModItems.RICE_SEEDS, p), crop());
	/** El frijol se planta directamente. */
	public static final Block BEAN_CROP = register("bean_crop", p -> new ModCropBlock(() -> ModItems.BEANS, p), crop());

	// ---- Fase 3: comida en bloque (como el pastel) ----
	public static final Block PIZZA = register("pizza", com.bigdragon.cosechaviva.block.PizzaBlock::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.POPPED));
	public static final Block STRAWBERRY_CAKE = register("strawberry_cake", com.bigdragon.cosechaviva.block.StrawberryCakeBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).forceSolidOn().strength(0.5F).sound(SoundType.WOOL)
					.pushReaction(PushReaction.POPPED));

	private ModBlocks() {
	}

	/** Mismas propiedades que la zanahoria y la papa vanilla. */
	private static BlockBehaviour.Properties crop() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak()
				.sound(SoundType.CROP).pushReaction(PushReaction.POPPED);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CosechaViva.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
	}
}
