package com.bigdragon.cosechaviva.datagen;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.VillagerTradeTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;

import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;
import com.bigdragon.cosechaviva.registry.ModTrades;

/** Tags de bloques, ítems (vanilla y convencionales {@code c:}) y comercios. */
public final class ModTagProviders {
	private ModTagProviders() {
	}

	private static ResourceKey<Block> key(Block block) {
		return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
	}

	private static ResourceKey<Item> key(Item item) {
		return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
	}

	/** Mapa con el orden de los argumentos (Map.of cambia de orden en cada ejecución y ensuciaría el git). */
	private static Map<String, Item> ordered(Object... pairs) {
		Map<String, Item> out = new java.util.LinkedHashMap<>();
		for (int i = 0; i < pairs.length; i += 2) {
			out.put((String) pairs[i], (Item) pairs[i + 1]);
		}
		return out;
	}

	private static TagKey<Item> c(String path) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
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

	public static class Items extends FabricTagsProvider.ItemTagsProvider {
		public Items(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			// ---- Convencionales: c:crops/<nombre>, c:seeds/<nombre> (y cada uno dentro de c:crops / c:seeds) ----
			Map<String, Item> crops = ordered("tomato", ModItems.TOMATO, "onion", ModItems.ONION, "lettuce", ModItems.LETTUCE,
					"strawberry", ModItems.STRAWBERRY, "corn", ModItems.CORN, "chili", ModItems.CHILI, "rice", ModItems.RICE,
					"bean", ModItems.BEANS);
			crops.forEach((name, item) -> {
				builder(c("crops/" + name)).add(key(item));
				builder(ConventionalItemTags.CROPS).addTag(c("crops/" + name));
			});
			Map<String, Item> seeds = ordered("tomato", ModItems.TOMATO_SEEDS, "lettuce", ModItems.LETTUCE_SEEDS,
					"corn", ModItems.CORN_KERNELS, "chili", ModItems.CHILI_SEEDS, "rice", ModItems.RICE_SEEDS);
			seeds.forEach((name, item) -> {
				builder(c("seeds/" + name)).add(key(item));
				builder(ConventionalItemTags.SEEDS).addTag(c("seeds/" + name));
			});

			// ---- c:foods: todo lo comestible; subtags donde encaja ----
			// (En datagen los componentes de los ítems aún no están enlazados: lo que no se come va en una lista.)
			java.util.Set<Item> notFood = java.util.Set.of(ModItems.RICE, ModItems.BEANS, ModItems.CORN_DOUGH, ModItems.CORN_HUSK,
					ModItems.FLOUR_DOUGH, ModItems.RAW_POPCORN, ModItems.RAW_QUESADILLA, ModItems.RAW_TAMALE, ModItems.RAW_STUFFED_CHILI,
					ModItems.RAW_PIZZA);
			for (Item item : ModItems.all()) {
				if (!ModItems.seeds().contains(item) && !notFood.contains(item)) {
					builder(ConventionalItemTags.FOODS).add(key(item));
				}
			}
			builder(ConventionalItemTags.EDIBLE_WHEN_PLACED_FOODS).add(key(ModItems.PIZZA), key(ModItems.STRAWBERRY_CAKE));
			builder(ConventionalItemTags.FRUIT_FOODS).add(key(ModItems.STRAWBERRY));
			builder(ConventionalItemTags.BERRY_FOODS).add(key(ModItems.STRAWBERRY));
			builder(ConventionalItemTags.VEGETABLE_FOODS).add(key(ModItems.TOMATO), key(ModItems.ONION), key(ModItems.LETTUCE),
					key(ModItems.CORN), key(ModItems.CHILI), key(ModItems.ROASTED_CORN), key(ModItems.ROASTED_TOMATO));
			builder(ConventionalItemTags.SOUP_FOODS).add(key(ModItems.TOMATO_SOUP), key(ModItems.POZOLE));
			builder(ConventionalItemTags.COOKED_MEAT_FOODS).add(key(ModItems.CHOPPED_STEAK));
			builder(ConventionalItemTags.DOUGH_FOODS).add(key(ModItems.CORN_DOUGH), key(ModItems.FLOUR_DOUGH));
			builder(ConventionalItemTags.BREAD_FOODS).add(key(ModItems.TORTILLA));
			builder(ConventionalItemTags.DRINKS).add(key(ModItems.STRAWBERRY_WATER), key(ModItems.STRAWBERRY_JAM));
			builder(ConventionalItemTags.JUICE_DRINKS).add(key(ModItems.STRAWBERRY_WATER));
			builder(ConventionalItemTags.DRINK_CONTAINING_BOTTLE).add(key(ModItems.STRAWBERRY_WATER), key(ModItems.STRAWBERRY_JAM));

			// ---- Animales ----
			// Gallinas: todas las semillas nuevas (criar y que te sigan).
			builder(ItemTags.CHICKEN_FOOD).add(key(ModItems.TOMATO_SEEDS), key(ModItems.LETTUCE_SEEDS), key(ModItems.CORN_KERNELS),
					key(ModItems.CHILI_SEEDS), key(ModItems.RICE_SEEDS));
			// Cerdos: mazorcas y tomates.
			builder(ItemTags.PIG_FOOD).add(key(ModItems.CORN), key(ModItems.TOMATO));
			// Zorros: fresas (como las bayas dulces).
			builder(ItemTags.FOX_FOOD).add(key(ModItems.STRAWBERRY));

			// ---- Aldeanos granjeros: recogen y plantan los cultivos nuevos (no el arbusto de fresas: va en pasto) ----
			Item[] plantable = { ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CORN_KERNELS, ModItems.CHILI_SEEDS,
					ModItems.RICE_SEEDS, ModItems.ONION, ModItems.BEANS };
			for (Item item : plantable) {
				builder(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(key(item));
				builder(ItemTags.VILLAGER_PICKS_UP).add(key(item));
			}
		}
	}

	public static class Trades extends FabricTagsProvider<VillagerTrade> {
		public Trades(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, Registries.VILLAGER_TRADE, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			ModTrades.farmerTradeKeys().forEach(k -> builder(ModTrades.FARMER_SEEDS_TAG).add(k));
			// El comerciante errante puede ofrecer fresas o granos de maíz (entre sus 5 ofertas comunes).
			ModTrades.wanderingTradeKeys().forEach(k -> builder(VillagerTradeTags.WANDERING_TRADER_COMMON).add(k));
		}
	}
}
