package com.bigdragon.cosechaviva.registry;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;

/**
 * Todos los valores de comida del mod en un solo lugar, para balancearlos fácilmente (sección 5 de la especificación).
 * {@code nutrition} = puntos de hambre (2 = un muslo completo); {@code saturation} = modificador de saturación
 * (vanilla: pan 0.6, filete 0.8).
 */
public final class ModFoods {
	/** Comida que se come rápido (como el alga seca: 0,8 s en vez de 1,6 s). */
	public static final Consumable FAST = Consumables.defaultFood().consumeSeconds(0.8F).build();

	// ---- 5.1 Crudos / simples ----
	public static final FoodProperties TOMATO = food(2, 0.3F);
	public static final FoodProperties ONION = food(1, 0.2F);
	public static final FoodProperties LETTUCE = food(1, 0.3F);
	/** Se come rápido ({@link #FAST}). */
	public static final FoodProperties STRAWBERRY = food(2, 0.2F);
	/** Se come rápido ({@link #FAST}). */
	public static final FoodProperties CHILI = food(1, 0.1F);
	public static final FoodProperties CORN = food(2, 0.3F);

	private ModFoods() {
	}

	private static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}
}
