package com.bigdragon.cosechaviva.registry;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;

/**
 * Todos los valores de comida del mod en un solo lugar, para balancearlos fácilmente (sección 5 de la especificación).
 * {@code nutrition} = puntos de hambre (2 = un muslo completo); {@code saturation} = modificador de saturación
 * (vanilla: pan 0.6, filete 0.8). Los efectos van en los {@link Consumable} (duración en ticks: 20 = 1 s).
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
	public static final FoodProperties ROASTED_CORN = food(5, 0.6F);
	/** Se come rápido ({@link #FAST}); en tazón. */
	public static final FoodProperties POPCORN = food(3, 0.3F);
	public static final FoodProperties ROASTED_TOMATO = food(3, 0.5F);

	// ---- Ingredientes que se pueden comer (la especificación no da números: valores modestos) ----
	public static final FoodProperties TORTILLA = food(2, 0.2F);
	public static final FoodProperties CHEESE = food(2, 0.4F);
	/** En tazón. */
	public static final FoodProperties RED_SALSA = food(2, 0.2F);
	/** En tazón. */
	public static final FoodProperties COOKED_RICE = food(4, 0.4F);
	/** En tazón. */
	public static final FoodProperties COOKED_BEANS = food(5, 0.5F);
	public static final FoodProperties CHOPPED_STEAK = food(3, 0.6F);

	// ---- 5.2 Cocina mexicana ----
	public static final FoodProperties TACO_ASADA = food(8, 0.8F);
	public static final FoodProperties CHICKEN_TACO = food(7, 0.8F);
	public static final FoodProperties QUESADILLA = food(6, 0.7F);
	public static final FoodProperties TAMALE = food(9, 0.8F);
	/** En tazón; Regeneración I 5 s. */
	public static final FoodProperties POZOLE = food(10, 0.9F);
	public static final Consumable POZOLE_EFFECT = eatWith(MobEffects.REGENERATION, 5);
	/** Resistencia al fuego 10 s. */
	public static final FoodProperties STUFFED_CHILI = food(6, 0.7F);
	public static final Consumable STUFFED_CHILI_EFFECT = eatWith(MobEffects.FIRE_RESISTANCE, 10);
	/** En tazón. */
	public static final FoodProperties RICE_AND_BEANS = food(9, 0.8F);
	/** Bebida en botella; Velocidad I 10 s. */
	public static final FoodProperties STRAWBERRY_WATER = alwaysEdible(3, 0.3F);
	public static final Consumable STRAWBERRY_WATER_EFFECT = Consumables.defaultDrink()
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 10 * 20, 0))).build();

	// ---- 5.3 Otras cocinas ----
	/** En tazón; quita el efecto Hambre. */
	public static final FoodProperties SALAD = food(6, 0.6F);
	public static final Consumable SALAD_EFFECT = Consumables.defaultFood()
			.onConsume(new RemoveStatusEffectsConsumeEffect(MobEffects.HUNGER)).build();
	/** En tazón. */
	public static final FoodProperties TOMATO_SOUP = food(7, 0.6F);
	public static final FoodProperties BURGER = food(11, 0.9F);
	public static final FoodProperties CHICKEN_SANDWICH = food(8, 0.7F);
	public static final FoodProperties ONIGIRI = food(5, 0.6F);
	/** Se come rápido ({@link #FAST}). */
	public static final FoodProperties SUSHI = food(4, 0.6F);
	/** En tazón. */
	public static final FoodProperties CHICKEN_RICE = food(10, 0.8F);
	/** Bebida en botella (como la miel). */
	public static final FoodProperties STRAWBERRY_JAM = alwaysEdible(4, 0.3F);
	public static final Consumable STRAWBERRY_JAM_DRINK = Consumables.defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.HONEY_DRINK).build();
	public static final FoodProperties JAM_BREAD = food(8, 0.6F);

	// ---- Bloques por rebanadas ----
	/** Cada una de las 6 rebanadas de pizza. */
	public static final int PIZZA_SLICE_NUTRITION = 3;
	public static final float PIZZA_SLICE_SATURATION = 0.5F;
	/** Cada una de las 7 rebanadas del pastel de fresa. */
	public static final int CAKE_SLICE_NUTRITION = 3;
	public static final float CAKE_SLICE_SATURATION = 0.2F;
	/** Al comer la última rebanada del pastel de fresa: Absorción I 3 s. */
	public static List<MobEffectInstance> cakeLastSliceEffects() {
		return List.of(new MobEffectInstance(MobEffects.ABSORPTION, 3 * 20, 0));
	}

	private ModFoods() {
	}

	private static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	/** Las bebidas se pueden tomar con la barra llena, como la miel. */
	private static FoodProperties alwaysEdible(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build();
	}

	private static Consumable eatWith(Holder<MobEffect> effect, int seconds) {
		return Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, seconds * 20, 0))).build();
	}
}
