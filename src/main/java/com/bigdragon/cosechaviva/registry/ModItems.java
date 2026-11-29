package com.bigdragon.cosechaviva.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import com.bigdragon.cosechaviva.CosechaViva;

/**
 * Ítems del mod. Cada ítem se anota en una lista (semillas, cosechas; luego ingredientes y comidas) que decide su
 * orden en la pestaña del mod. Compostaje con las probabilidades de vanilla: semillas {@code COMPOSTABLE_LOW} (30 %),
 * cosechas {@code MEDIUM} (65 %), comidas simples {@code MEDIUM_HIGH} (85 %), elaboradas {@code ALWAYS_ADD_ONE} (100 %).
 */
public final class ModItems {
	private static final List<Item> SEEDS = new ArrayList<>();
	private static final List<Item> CROPS = new ArrayList<>();

	// ---- Fase 1: semillas ----
	public static final Item TOMATO_SEEDS = seed("tomato_seeds", ModBlocks.TOMATO_CROP);
	public static final Item LETTUCE_SEEDS = seed("lettuce_seeds", ModBlocks.LETTUCE_CROP);
	// ---- Fase 2: semillas ----
	public static final Item CORN_KERNELS = seed("corn_kernels", ModBlocks.CORN_CROP);
	public static final Item CHILI_SEEDS = seed("chili_seeds", ModBlocks.CHILI_CROP);
	public static final Item RICE_SEEDS = seed("rice_seeds", ModBlocks.RICE_CROP);

	// ---- Fase 1: cosechas ----
	public static final Item TOMATO = register("tomato", Item::new, new Item.Properties().food(ModFoods.TOMATO)
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);
	/** La cebolla se planta directamente, como la papa. */
	public static final Item ONION = register("onion", plants(ModBlocks.ONION_CROP), new Item.Properties().food(ModFoods.ONION)
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);
	public static final Item LETTUCE = register("lettuce", Item::new, new Item.Properties().food(ModFoods.LETTUCE)
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);
	/** La fresa planta el arbusto, como las bayas dulces. */
	public static final Item STRAWBERRY = register("strawberry", plants(ModBlocks.STRAWBERRY_BUSH), new Item.Properties()
			.food(ModFoods.STRAWBERRY, ModFoods.FAST).compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);

	// ---- Fase 2: cosechas ----
	/** Mazorca. */
	public static final Item CORN = register("corn", Item::new, new Item.Properties().food(ModFoods.CORN)
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);
	public static final Item CHILI = register("chili", Item::new, new Item.Properties().food(ModFoods.CHILI, ModFoods.FAST)
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);
	/** Arroz crudo: ingrediente, no se come así. */
	public static final Item RICE = register("rice", Item::new, new Item.Properties()
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);
	/** Frijoles crudos: se plantan directamente; se comen cocidos (fase 3). */
	public static final Item BEANS = register("beans", plants(ModBlocks.BEAN_CROP), new Item.Properties()
			.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), CROPS);

	private ModItems() {
	}

	/** Semillas: el ítem que planta el cultivo (con nombre de ítem, no del bloque). */
	private static Item seed(String name, Block crop) {
		return register(name, plants(crop), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW), SEEDS);
	}

	/** Un {@link BlockItem} que coloca {@code block} pero se llama como el ítem (vanilla: {@code createBlockItemWithCustomItemName}). */
	private static Function<Item.Properties, Item> plants(Block block) {
		return p -> new BlockItem(block, p.useItemDescriptionPrefix());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties, List<Item> category) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CosechaViva.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		category.add(item);
		return item;
	}

	public static List<Item> seeds() {
		return Collections.unmodifiableList(SEEDS);
	}

	public static List<Item> crops() {
		return Collections.unmodifiableList(CROPS);
	}

	/** Todos los ítems en el orden de la pestaña: semillas, cosechas (luego ingredientes y comidas). */
	public static List<Item> all() {
		List<Item> out = new ArrayList<>(SEEDS);
		out.addAll(CROPS);
		return out;
	}

	public static void init() {
	}
}
