package com.bigdragon.cosechaviva.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModCreativeTabs;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Traducciones {@code es_mx} (principal) y {@code en_us}, una línea por texto con los dos idiomas juntos. Al compilar,
 * {@code es_mx} se copia a las demás variantes de español (ver {@code build.gradle}).
 */
public abstract class ModLanguageProvider extends FabricLanguageProvider {
	private record Entry(String key, String es, String en) {
	}

	private static List<Entry> entries() {
		List<Entry> l = new ArrayList<>();
		l.add(new Entry(ModCreativeTabs.TITLE, "Cosecha Viva", "Cosecha Viva"));

		// ---- Fase 1 ----
		item(l, ModItems.TOMATO_SEEDS, "Semillas de tomate", "Tomato Seeds");
		item(l, ModItems.TOMATO, "Tomate", "Tomato");
		item(l, ModItems.ONION, "Cebolla", "Onion");
		item(l, ModItems.LETTUCE_SEEDS, "Semillas de lechuga", "Lettuce Seeds");
		item(l, ModItems.LETTUCE, "Lechuga", "Lettuce");
		item(l, ModItems.STRAWBERRY, "Fresa", "Strawberry");
		block(l, ModBlocks.TOMATO_CROP, "Tomatera", "Tomato Plant");
		block(l, ModBlocks.ONION_CROP, "Cebollas", "Onions");
		block(l, ModBlocks.LETTUCE_CROP, "Lechugas", "Lettuce Plant");
		block(l, ModBlocks.STRAWBERRY_BUSH, "Arbusto de fresas", "Strawberry Bush");

		// ---- Fase 2 ----
		item(l, ModItems.CORN_KERNELS, "Granos de maíz", "Corn Kernels");
		item(l, ModItems.CORN, "Mazorca", "Corn Cob");
		item(l, ModItems.CHILI_SEEDS, "Semillas de chile", "Chili Seeds");
		item(l, ModItems.CHILI, "Chile", "Chili Pepper");
		item(l, ModItems.RICE_SEEDS, "Semillas de arroz", "Rice Seeds");
		item(l, ModItems.RICE, "Arroz", "Rice");
		item(l, ModItems.BEANS, "Frijoles", "Beans");
		block(l, ModBlocks.CORN_CROP, "Milpa", "Corn Stalk");
		block(l, ModBlocks.CHILI_CROP, "Mata de chile", "Chili Plant");
		block(l, ModBlocks.RICE_CROP, "Arrozal", "Rice Plant");
		block(l, ModBlocks.BEAN_CROP, "Frijolar", "Bean Plant");
		return l;
	}

	private static void item(List<Entry> l, Item item, String es, String en) {
		l.add(new Entry(item.getDescriptionId(), es, en));
	}

	private static void block(List<Entry> l, Block block, String es, String en) {
		l.add(new Entry(block.getDescriptionId(), es, en));
	}

	private final boolean spanish;

	protected ModLanguageProvider(FabricPackOutput output, String code, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, code, registries);
		this.spanish = code.startsWith("es");
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
		for (Entry e : entries()) {
			builder.add(e.key(), spanish ? e.es() : e.en());
		}
	}

	public static class Spanish extends ModLanguageProvider {
		public Spanish(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "es_mx", registries);
		}
	}

	public static class English extends ModLanguageProvider {
		public English(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "en_us", registries);
		}
	}
}
