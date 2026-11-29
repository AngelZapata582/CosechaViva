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
import com.bigdragon.cosechaviva.block.ShortCropBlock;
import com.bigdragon.cosechaviva.block.StrawberryBushBlock;

public final class ModBlocks {
	// ---- Fase 1 ----
	public static final Block TOMATO_CROP = register("tomato_crop", p -> new ModCropBlock(() -> ModItems.TOMATO_SEEDS, p), crop());
	public static final Block ONION_CROP = register("onion_crop", p -> new ShortCropBlock(() -> ModItems.ONION, p), crop());
	public static final Block LETTUCE_CROP = register("lettuce_crop", p -> new ShortCropBlock(() -> ModItems.LETTUCE_SEEDS, p), crop());
	public static final Block STRAWBERRY_BUSH = register("strawberry_bush", StrawberryBushBlock::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.PLANT).randomTicks().noCollision().sound(SoundType.SWEET_BERRY_BUSH).pushReaction(PushReaction.POPPED));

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
