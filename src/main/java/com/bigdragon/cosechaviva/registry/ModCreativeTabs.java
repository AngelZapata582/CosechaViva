package com.bigdragon.cosechaviva.registry;

import java.util.stream.Stream;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import com.bigdragon.cosechaviva.CosechaViva;

/** Pestaña propia "Cosecha Viva" (ícono: tomate) y los ítems también en las pestañas vanilla que les tocan. */
public final class ModCreativeTabs {
	public static final ResourceKey<CreativeModeTab> MAIN_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, CosechaViva.id("main"));
	public static final String TITLE = "itemGroup.cosechaviva.main";

	// En 26.3 las claves de las pestañas vanilla son privadas en CreativeModeTabs.
	private static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = vanilla("food_and_drinks");
	private static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = vanilla("natural_blocks");
	private static final ResourceKey<CreativeModeTab> INGREDIENTS = vanilla("ingredients");

	private ModCreativeTabs() {
	}

	private static ResourceKey<CreativeModeTab> vanilla(String name) {
		return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(name));
	}

	public static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MAIN_KEY, FabricCreativeModeTab.builder()
				.title(Component.translatable(TITLE))
				.icon(() -> new ItemStack(ModItems.TOMATO))
				.displayItems((params, output) -> ModItems.all().forEach(output::accept))
				.build());

		// Semillas junto a las vanilla (Naturales); cosechas comestibles junto a las bayas (Comida y bebida).
		CreativeModeTabEvents.modifyOutputEvent(NATURAL_BLOCKS).register(output ->
				output.insertAfter(Items.TORCHFLOWER_SEEDS, ModItems.seeds().toArray(new Item[0])));
		// Cosechas e ingredientes comestibles junto a las bayas y las comidas al final de Comida y bebida (pizza y pastel
		// incluidos, como el pastel vanilla); lo que no se come (arroz, frijoles crudos, masas, crudos) en Ingredientes.
		CreativeModeTabEvents.modifyOutputEvent(FOOD_AND_DRINKS).register(output -> {
			output.insertAfter(Items.GLOW_BERRIES, Stream.concat(ModItems.crops().stream(), ModItems.ingredients().stream())
					.filter(ModCreativeTabs::edible).toArray(Item[]::new));
			ModItems.meals().forEach(output::accept);
		});
		CreativeModeTabEvents.modifyOutputEvent(INGREDIENTS).register(output ->
				output.insertAfter(Items.WHEAT, Stream.concat(ModItems.crops().stream(), ModItems.ingredients().stream())
						.filter(i -> !edible(i)).toArray(Item[]::new)));
	}

	private static boolean edible(Item item) {
		return item.components().has(DataComponents.FOOD);
	}
}
