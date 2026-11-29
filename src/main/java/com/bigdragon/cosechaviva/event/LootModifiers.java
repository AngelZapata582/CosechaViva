package com.bigdragon.cosechaviva.event;

import java.util.List;
import java.util.Set;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Cambios a loot tables vanilla:
 * <ul>
 * <li>Fase 2: el pasto suelta a veces semillas del mod.</li>
 * <li>Fase 4: los cofres de las casas de aldea pueden traer semillas del mod.</li>
 * </ul>
 */
public final class LootModifiers {
	/** Probabilidad de cada tipo de semilla al romper pasto (corto o alto). */
	public static final float GRASS_SEED_CHANCE = 0.02f;
	/** Probabilidad de que un cofre de casa de aldea traiga semillas del mod (1–3 de un tipo). */
	public static final float VILLAGE_CHEST_CHANCE = 0.25f;

	public static final Set<ResourceKey<LootTable>> VILLAGE_HOUSES = Set.of(BuiltInLootTables.VILLAGE_PLAINS_HOUSE,
			BuiltInLootTables.VILLAGE_SAVANNA_HOUSE, BuiltInLootTables.VILLAGE_DESERT_HOUSE, BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
			BuiltInLootTables.VILLAGE_SNOWY_HOUSE);

	private LootModifiers() {
	}

	public static void init() {
		List<Item> grassSeeds = List.of(ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CHILI_SEEDS, ModItems.RICE_SEEDS);
		List<Item> chestSeeds = List.of(ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CORN_KERNELS, ModItems.CHILI_SEEDS,
				ModItems.RICE_SEEDS, ModItems.BEANS, ModItems.ONION, ModItems.STRAWBERRY);
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}
			boolean grass = Blocks.SHORT_GRASS.getLootTable().filter(key::equals).isPresent()
					|| Blocks.TALL_GRASS.getLootTable().filter(key::equals).isPresent();
			if (grass) {
				for (Item seed : grassSeeds) {
					builder.withPool(LootPool.lootPool()
							.add(LootItem.lootTableItem(seed))
							.when(LootItemRandomChanceCondition.randomChance(GRASS_SEED_CHANCE)));
				}
			}
			if (VILLAGE_HOUSES.contains(key)) {
				LootPool.Builder pool = LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(VILLAGE_CHEST_CHANCE));
				for (Item seed : chestSeeds) {
					pool.add(LootItem.lootTableItem(seed).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))));
				}
				builder.withPool(pool);
			}
		});
	}
}
