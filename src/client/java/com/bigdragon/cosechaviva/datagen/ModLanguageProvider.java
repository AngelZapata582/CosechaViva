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

		// ---- Fase 3: ingredientes ----
		item(l, ModItems.CORN_DOUGH, "Masa de maíz", "Corn Dough");
		item(l, ModItems.TORTILLA, "Tortilla", "Tortilla");
		item(l, ModItems.CORN_HUSK, "Hoja de maíz", "Corn Husk");
		item(l, ModItems.CHEESE, "Queso", "Cheese");
		item(l, ModItems.FLOUR_DOUGH, "Masa de harina", "Flour Dough");
		item(l, ModItems.RED_SALSA, "Salsa roja", "Red Salsa");
		item(l, ModItems.COOKED_RICE, "Arroz cocido", "Cooked Rice");
		item(l, ModItems.COOKED_BEANS, "Frijoles cocidos", "Cooked Beans");
		item(l, ModItems.CHOPPED_STEAK, "Carne asada picada", "Chopped Steak");
		item(l, ModItems.RAW_POPCORN, "Tazón de granos de maíz", "Bowl of Corn Kernels");
		item(l, ModItems.RAW_QUESADILLA, "Quesadilla cruda", "Raw Quesadilla");
		item(l, ModItems.RAW_TAMALE, "Tamal crudo", "Raw Tamale");
		item(l, ModItems.RAW_STUFFED_CHILI, "Chile relleno crudo", "Raw Stuffed Chili");
		item(l, ModItems.RAW_PIZZA, "Pizza cruda", "Raw Pizza");
		// ---- Fase 3: comidas ----
		item(l, ModItems.ROASTED_CORN, "Elote asado", "Roasted Corn");
		item(l, ModItems.POPCORN, "Palomitas", "Popcorn");
		item(l, ModItems.ROASTED_TOMATO, "Tomate asado", "Roasted Tomato");
		item(l, ModItems.TACO_ASADA, "Taco de asada", "Steak Taco");
		item(l, ModItems.CHICKEN_TACO, "Taco de pollo", "Chicken Taco");
		item(l, ModItems.QUESADILLA, "Quesadilla", "Quesadilla");
		item(l, ModItems.TAMALE, "Tamal", "Tamale");
		item(l, ModItems.POZOLE, "Pozole", "Pozole");
		item(l, ModItems.STUFFED_CHILI, "Chile relleno", "Stuffed Chili");
		item(l, ModItems.RICE_AND_BEANS, "Frijoles con arroz", "Rice and Beans");
		item(l, ModItems.STRAWBERRY_WATER, "Agua de fresa", "Strawberry Water");
		item(l, ModItems.SALAD, "Ensalada", "Salad");
		item(l, ModItems.TOMATO_SOUP, "Sopa de tomate", "Tomato Soup");
		item(l, ModItems.BURGER, "Hamburguesa", "Burger");
		item(l, ModItems.CHICKEN_SANDWICH, "Sándwich de pollo", "Chicken Sandwich");
		item(l, ModItems.ONIGIRI, "Onigiri", "Onigiri");
		item(l, ModItems.SUSHI, "Sushi", "Sushi");
		item(l, ModItems.CHICKEN_RICE, "Arroz con pollo", "Chicken and Rice");
		item(l, ModItems.STRAWBERRY_JAM, "Mermelada de fresa", "Strawberry Jam");
		item(l, ModItems.JAM_BREAD, "Pan con mermelada", "Bread with Jam");
		block(l, ModBlocks.PIZZA, "Pizza", "Pizza");
		block(l, ModBlocks.STRAWBERRY_CAKE, "Pastel de fresa", "Strawberry Cake");

		// ---- Fase 4: nombres de los tags convencionales nuevos (los muestran los visores de recetas) ----
		String[][] crops = { { "tomato", "Tomates", "Tomatoes" }, { "onion", "Cebollas", "Onions" }, { "lettuce", "Lechugas", "Lettuce" },
				{ "strawberry", "Fresas", "Strawberries" }, { "corn", "Maíz", "Corn" }, { "chili", "Chiles", "Chili Peppers" },
				{ "rice", "Arroz", "Rice" }, { "bean", "Frijoles", "Beans" } };
		for (String[] c : crops) {
			l.add(new Entry("tag.item.c.crops." + c[0], "Cultivos: " + c[1].toLowerCase(), c[2] + " Crops"));
		}
		String[][] seeds = { { "tomato", "tomate", "Tomato" }, { "lettuce", "lechuga", "Lettuce" }, { "corn", "maíz", "Corn" },
				{ "chili", "chile", "Chili" }, { "rice", "arroz", "Rice" } };
		for (String[] s : seeds) {
			l.add(new Entry("tag.item.c.seeds." + s[0], "Semillas de " + s[1], s[2] + " Seeds"));
		}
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
