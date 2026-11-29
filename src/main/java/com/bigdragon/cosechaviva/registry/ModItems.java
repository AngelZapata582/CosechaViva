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
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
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
	private static final List<Item> INGREDIENTS = new ArrayList<>();
	private static final List<Item> MEALS = new ArrayList<>();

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

	// ---- Fase 3: ingredientes (sección 4) ----
	public static final Item CORN_DOUGH = ingredient("corn_dough", new Item.Properties());
	public static final Item TORTILLA = ingredient("tortilla", new Item.Properties().food(ModFoods.TORTILLA));
	public static final Item CORN_HUSK = ingredient("corn_husk", new Item.Properties());
	public static final Item CHEESE = ingredient("cheese", new Item.Properties().food(ModFoods.CHEESE));
	public static final Item FLOUR_DOUGH = ingredient("flour_dough", new Item.Properties());
	public static final Item RED_SALSA = ingredient("red_salsa", bowl(ModFoods.RED_SALSA, null));
	public static final Item COOKED_RICE = ingredient("cooked_rice", bowl(ModFoods.COOKED_RICE, null));
	public static final Item COOKED_BEANS = ingredient("cooked_beans", bowl(ModFoods.COOKED_BEANS, null));
	public static final Item CHOPPED_STEAK = ingredient("chopped_steak", new Item.Properties().food(ModFoods.CHOPPED_STEAK));
	// Crudos que se cocinan en el horno.
	/** Tazón con granos de maíz: en el horno se vuelve palomitas. */
	public static final Item RAW_POPCORN = ingredient("raw_popcorn", new Item.Properties().stacksTo(16));
	public static final Item RAW_QUESADILLA = ingredient("raw_quesadilla", new Item.Properties());
	public static final Item RAW_TAMALE = ingredient("raw_tamale", new Item.Properties());
	public static final Item RAW_STUFFED_CHILI = ingredient("raw_stuffed_chili", new Item.Properties());
	public static final Item RAW_PIZZA = ingredient("raw_pizza", new Item.Properties().stacksTo(1));

	// ---- Fase 3: comidas simples (5.1) ----
	public static final Item ROASTED_CORN = meal("roasted_corn", new Item.Properties().food(ModFoods.ROASTED_CORN), false);
	public static final Item POPCORN = meal("popcorn", bowl(ModFoods.POPCORN, ModFoods.FAST), false);
	public static final Item ROASTED_TOMATO = meal("roasted_tomato", new Item.Properties().food(ModFoods.ROASTED_TOMATO), false);

	// ---- Fase 3: cocina mexicana (5.2) ----
	public static final Item TACO_ASADA = meal("taco_asada", new Item.Properties().food(ModFoods.TACO_ASADA), true);
	public static final Item CHICKEN_TACO = meal("chicken_taco", new Item.Properties().food(ModFoods.CHICKEN_TACO), true);
	public static final Item QUESADILLA = meal("quesadilla", new Item.Properties().food(ModFoods.QUESADILLA), true);
	public static final Item TAMALE = meal("tamale", new Item.Properties().food(ModFoods.TAMALE), true);
	public static final Item POZOLE = meal("pozole", bowl(ModFoods.POZOLE, ModFoods.POZOLE_EFFECT), true);
	public static final Item STUFFED_CHILI = meal("stuffed_chili", new Item.Properties().food(ModFoods.STUFFED_CHILI, ModFoods.STUFFED_CHILI_EFFECT), true);
	public static final Item RICE_AND_BEANS = meal("rice_and_beans", bowl(ModFoods.RICE_AND_BEANS, null), true);
	public static final Item STRAWBERRY_WATER = meal("strawberry_water", bottle(ModFoods.STRAWBERRY_WATER, ModFoods.STRAWBERRY_WATER_EFFECT), true);

	// ---- Fase 3: otras cocinas (5.3) ----
	public static final Item SALAD = meal("salad", bowl(ModFoods.SALAD, ModFoods.SALAD_EFFECT), true);
	public static final Item TOMATO_SOUP = meal("tomato_soup", bowl(ModFoods.TOMATO_SOUP, null), true);
	public static final Item BURGER = meal("burger", new Item.Properties().food(ModFoods.BURGER), true);
	public static final Item CHICKEN_SANDWICH = meal("chicken_sandwich", new Item.Properties().food(ModFoods.CHICKEN_SANDWICH), true);
	public static final Item ONIGIRI = meal("onigiri", new Item.Properties().food(ModFoods.ONIGIRI), true);
	public static final Item SUSHI = meal("sushi", new Item.Properties().food(ModFoods.SUSHI, ModFoods.FAST), true);
	public static final Item CHICKEN_RICE = meal("chicken_rice", bowl(ModFoods.CHICKEN_RICE, null), true);
	public static final Item STRAWBERRY_JAM = meal("strawberry_jam", bottle(ModFoods.STRAWBERRY_JAM, ModFoods.STRAWBERRY_JAM_DRINK), true);
	public static final Item JAM_BREAD = meal("jam_bread", new Item.Properties().food(ModFoods.JAM_BREAD), true);
	public static final Item PIZZA = meal("pizza", p -> new BlockItem(ModBlocks.PIZZA, p.useBlockDescriptionPrefix()),
			new Item.Properties().stacksTo(1), true);
	public static final Item STRAWBERRY_CAKE = meal("strawberry_cake", p -> new BlockItem(ModBlocks.STRAWBERRY_CAKE, p.useBlockDescriptionPrefix()),
			new Item.Properties().stacksTo(1), true);

	private ModItems() {
	}

	/** Comida en tazón: no se apila, devuelve el tazón al comerla y al usarla en una receta. */
	private static Item.Properties bowl(FoodProperties food, Consumable consumable) {
		Item.Properties p = new Item.Properties().stacksTo(1).usingConvertsTo(Items.BOWL).craftRemainder(Items.BOWL);
		return consumable == null ? p.food(food) : p.food(food, consumable);
	}

	/** Bebida en botella: se apila de 16, devuelve la botella al tomarla y al usarla en una receta. */
	private static Item.Properties bottle(FoodProperties food, Consumable consumable) {
		return new Item.Properties().stacksTo(16).food(food, consumable).usingConvertsTo(Items.GLASS_BOTTLE).craftRemainder(Items.GLASS_BOTTLE);
	}

	/** Ingrediente intermedio: compostaje 85 %. */
	private static Item ingredient(String name, Item.Properties properties) {
		return register(name, Item::new, properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH), INGREDIENTS);
	}

	/** Comida: simple 85 %, elaborada 100 % de compostaje. */
	private static Item meal(String name, Item.Properties properties, boolean elaborate) {
		return meal(name, Item::new, properties, elaborate);
	}

	private static Item meal(String name, Function<Item.Properties, Item> factory, Item.Properties properties, boolean elaborate) {
		return register(name, factory, properties.compostable(elaborate ? ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE
				: ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH), MEALS);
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

	public static List<Item> ingredients() {
		return Collections.unmodifiableList(INGREDIENTS);
	}

	public static List<Item> meals() {
		return Collections.unmodifiableList(MEALS);
	}

	/** Todos los ítems en el orden de la pestaña: semillas, cosechas, ingredientes y comidas. */
	public static List<Item> all() {
		List<Item> out = new ArrayList<>(SEEDS);
		out.addAll(CROPS);
		out.addAll(INGREDIENTS);
		out.addAll(MEALS);
		return out;
	}

	public static void init() {
	}
}
