package com.bigdragon.cosechaviva.event;

import java.util.List;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import com.bigdragon.cosechaviva.registry.ModItems;

/** Cambios a loot tables vanilla. Fase 2: el pasto suelta a veces semillas del mod. */
public final class LootModifiers {
	/** Probabilidad de cada tipo de semilla al romper pasto (corto o alto). */
	public static final float GRASS_SEED_CHANCE = 0.02f;

	private LootModifiers() {
	}

	public static void init() {
		List<Item> grassSeeds = List.of(ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CHILI_SEEDS, ModItems.RICE_SEEDS);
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
		});
	}
}
