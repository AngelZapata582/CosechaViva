package com.bigdragon.cosechaviva.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import com.bigdragon.cosechaviva.CosechaViva;
import com.bigdragon.cosechaviva.recipe.KitchenRecipe;

/** Tipos de receta propios. Las recetas en sí las escribe el datagen ({@code datagen/ModRecipeProvider}). */
public final class ModRecipes {
	private ModRecipes() {
	}

	public static void init() {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, CosechaViva.id("kitchen"), KitchenRecipe.SERIALIZER);
	}
}
