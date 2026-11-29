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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
import com.bigdragon.cosechaviva.block.TallCornBlock;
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
		// Chile: 1–3 chiles + 0–1 semilla.
		add(ModBlocks.CHILI_CROP, crop(ModBlocks.CHILI_CROP, CropBlock.AGE, 7,
				ModItems.CHILI, 1, 3, ModItems.CHILI_SEEDS, 0, 1));
		// Arroz: 1–2 arroz + 0–2 semillas.
		add(ModBlocks.RICE_CROP, crop(ModBlocks.RICE_CROP, CropBlock.AGE, 7,
				ModItems.RICE, 1, 2, ModItems.RICE_SEEDS, 0, 2));
		// Frijol (se planta él mismo): 2–4 frijoles.
		add(ModBlocks.BEAN_CROP, crop(ModBlocks.BEAN_CROP, CropBlock.AGE, 7,
				ModItems.BEANS, 2, 4, null, 0, 0));
		// Maíz: 1–2 mazorcas + 0–2 granos. Solo la mitad de abajo tiene loot (romper la de arriba rompe la de abajo).
		add(ModBlocks.CORN_CROP, cropWhen(ModBlocks.CORN_CROP, CropBlock.AGE, 7,
				ModItems.CORN, 1, 2, ModItems.CORN_KERNELS, 0, 2,
				MatchBlock.blockMatches(this.blocks, ModBlocks.CORN_CROP,
						StatePropertiesPredicate.Builder.properties().hasProperty(TallCornBlock.HALF, DoubleBlockHalf.LOWER))));
		// Pizza y pastel de fresa: como el pastel vanilla, romperlos no suelta nada.
		add(ModBlocks.PIZZA, noDrop());
		add(ModBlocks.STRAWBERRY_CAKE, noDrop());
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
		return cropWhen(block, age, maxAge, crop, cropMin, cropMax, seed, seedMin, seedMax, null);
	}

	/** Como {@link #crop}, pero todos los pools exigen además {@code only} (si no es null). */
	private LootTable.Builder cropWhen(Block block, IntegerProperty age, int maxAge, Item crop, int cropMin, int cropMax,
			Item seed, int seedMin, int seedMax, LootItemCondition.Builder only) {
		LootItemCondition.Builder mature = atAge(block, age, maxAge);
		Item planted = seed != null ? seed : crop;
		LootPool.Builder immaturePool = LootPool.lootPool()
				.add(LootItem.lootTableItem(planted).when(mature.invert()));
		LootPool.Builder cropPool = LootPool.lootPool()
				.when(mature)
				.add(LootItem.lootTableItem(crop)
						.apply(SetItemCountFunction.setCount(ContextIntProviders.between(cropMin, cropMax)))
						.apply(ApplyBonusCount.addUniformBonusCount(fortune())));
		LootPool.Builder seedPool = seed == null ? null : LootPool.lootPool()
				.when(mature)
				.add(LootItem.lootTableItem(seed)
						.apply(SetItemCountFunction.setCount(ContextIntProviders.between(seedMin, seedMax))));
		LootTable.Builder table = LootTable.lootTable();
		for (LootPool.Builder pool : java.util.Arrays.asList(immaturePool, cropPool, seedPool)) {
			if (pool != null) {
				if (only != null) {
					pool.when(only);
				}
				table.withPool(pool);
			}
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
