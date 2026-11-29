package com.bigdragon.cosechaviva.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

import com.bigdragon.cosechaviva.block.ShortCropBlock;
import com.bigdragon.cosechaviva.block.StrawberryBushBlock;
import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Lo que sueltan los cultivos al romperlos (sección 3). Sin madurar devuelven lo que se plantó. Fortuna suma
 * cosecha como en las zanahorias vanilla.
 */
public class ModBlockLootProvider extends FabricBlockLootSubProvider {
	public ModBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		// Tomate: 1–3 tomates + 0–2 semillas.
		add(ModBlocks.TOMATO_CROP, crop(ModBlocks.TOMATO_CROP, CropBlock.AGE, 7,
				ModItems.TOMATO, 1, 3, ModItems.TOMATO_SEEDS, 0, 2));
		// Lechuga: 1 lechuga + 0–2 semillas.
		add(ModBlocks.LETTUCE_CROP, crop(ModBlocks.LETTUCE_CROP, ShortCropBlock.AGE, 3,
				ModItems.LETTUCE, 1, 1, ModItems.LETTUCE_SEEDS, 0, 2));
		// Cebolla (se planta ella misma): 1–3 cebollas.
		add(ModBlocks.ONION_CROP, crop(ModBlocks.ONION_CROP, ShortCropBlock.AGE, 3,
				ModItems.ONION, 1, 3, null, 0, 0));
		// Arbusto de fresas: roto maduro, 1–3 fresas; en la etapa 2, 1. Lo normal es cosecharlo con clic derecho.
		add(ModBlocks.STRAWBERRY_BUSH, applyExplosionDecay(ModBlocks.STRAWBERRY_BUSH, LootTable.lootTable()
				.withPool(LootPool.lootPool()
						.when(atAge(ModBlocks.STRAWBERRY_BUSH, StrawberryBushBlock.AGE, 3))
						.add(LootItem.lootTableItem(ModItems.STRAWBERRY))
						.apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
						.apply(ApplyBonusCount.addUniformBonusCount(fortune())))
				.withPool(LootPool.lootPool()
						.when(atAge(ModBlocks.STRAWBERRY_BUSH, StrawberryBushBlock.AGE, 2))
						.add(LootItem.lootTableItem(ModItems.STRAWBERRY)))));
	}

	/**
	 * Cultivo: sin madurar suelta 1 de lo que se planta ({@code seed}, o la cosecha si {@code seed} es null); maduro
	 * suelta {@code crop} (min–max, + fortuna) y {@code seed} (min–max).
	 */
	private LootTable.Builder crop(Block block, IntegerProperty age, int maxAge, Item crop, int cropMin, int cropMax,
			Item seed, int seedMin, int seedMax) {
		LootItemCondition.Builder mature = atAge(block, age, maxAge);
		Item planted = seed != null ? seed : crop;
		LootTable.Builder table = LootTable.lootTable()
				.withPool(LootPool.lootPool()
						.add(LootItem.lootTableItem(planted).when(mature.invert())))
				.withPool(LootPool.lootPool()
						.when(mature)
						.add(LootItem.lootTableItem(crop)
								.apply(SetItemCountFunction.setCount(ContextIntProviders.between(cropMin, cropMax)))
								.apply(ApplyBonusCount.addUniformBonusCount(fortune()))));
		if (seed != null) {
			table.withPool(LootPool.lootPool()
					.when(mature)
					.add(LootItem.lootTableItem(seed)
							.apply(SetItemCountFunction.setCount(ContextIntProviders.between(seedMin, seedMax)))));
		}
		return applyExplosionDecay(block, table);
	}

	private LootItemCondition.Builder atAge(Block block, IntegerProperty age, int value) {
		return MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(age, value));
	}

	private Holder<Enchantment> fortune() {
		return this.enchantments.getOrThrow(Enchantments.FORTUNE);
	}
}
