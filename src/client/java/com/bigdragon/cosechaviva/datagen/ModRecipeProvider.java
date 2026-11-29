package com.bigdragon.cosechaviva.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;

import com.bigdragon.cosechaviva.recipe.KitchenRecipe;

import static com.bigdragon.cosechaviva.registry.ModItems.*;

/**
 * Todas las recetas (secciones 4 y 5). Las de cocina sin forma son {@code cosechaviva:kitchen} (ver
 * {@link KitchenRecipe}: devuelven bien botellas y tazones). Cada receta se desbloquea en el libro al conseguir su
 * ingrediente principal (el primero de cada llamada).
 */
public class ModRecipeProvider extends FabricRecipeProvider {
	/** Tiempo de horno vanilla para comida (ticks); el ahumador y la fogata usan la mitad y el triple, como vanilla. */
	private static final int SMELT_TIME = 200;

	public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public String getName() {
		return "Cosecha Viva recipes";
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes,
			BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			private final Ingredient waterBottle = DefaultCustomIngredients.components(Ingredient.of(Items.POTION),
					b -> b.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER)));
			private final RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);

			@Override
			public void buildRecipes() {
				ingredients();
				simpleFoods();
				mexican();
				otherCuisines();
			}

			// ---- 4. Ingredientes ----

			private void ingredients() {
				kitchen(CORN_DOUGH, 1).requires(CORN, 2).requires(waterBottle).unlockedBy("has_corn", has(CORN)).save(kitchenOutput(null));
				cook(CORN_DOUGH, TORTILLA, 0.1F);
				// 1 mazorca → 1 hoja de maíz + 1 grano (el grano vuelve a la mesa de trabajo).
				kitchen(CORN_HUSK, 1).requires(CORN).unlockedBy("has_corn", has(CORN)).save(kitchenOutput(new ItemStackTemplate(CORN_KERNELS)));
				// La cubeta de leche ya devuelve la cubeta (vanilla).
				kitchen(CHEESE, 3).requires(Items.MILK_BUCKET).unlockedBy("has_milk_bucket", has(Items.MILK_BUCKET)).save(kitchenOutput(null));
				kitchen(FLOUR_DOUGH, 1).requires(Items.WHEAT, 3).requires(waterBottle).unlockedBy("has_wheat", has(Items.WHEAT))
						.save(kitchenOutput(null));
				kitchen(RED_SALSA, 1).requires(TOMATO).requires(CHILI).requires(ONION).requires(Items.BOWL)
						.unlockedBy("has_tomato", has(TOMATO)).save(kitchenOutput(null));
				kitchen(COOKED_RICE, 1).requires(RICE, 2).requires(Items.BOWL).requires(waterBottle).unlockedBy("has_rice", has(RICE))
						.save(kitchenOutput(null));
				kitchen(COOKED_BEANS, 1).requires(BEANS, 3).requires(Items.BOWL).requires(waterBottle).unlockedBy("has_beans", has(BEANS))
						.save(kitchenOutput(null));
				kitchen(CHOPPED_STEAK, 2).requires(Items.COOKED_BEEF).unlockedBy("has_cooked_beef", has(Items.COOKED_BEEF))
						.save(kitchenOutput(null));
			}

			// ---- 5.1 Crudos / simples ----

			private void simpleFoods() {
				cook(CORN, ROASTED_CORN, 0.35F);
				cook(TOMATO, ROASTED_TOMATO, 0.35F);
				kitchen(RAW_POPCORN, 1).requires(CORN_KERNELS, 4).requires(Items.BOWL).unlockedBy("has_corn_kernels", has(CORN_KERNELS))
						.save(kitchenOutput(null));
				cook(RAW_POPCORN, POPCORN, 0.35F);
			}

			// ---- 5.2 Cocina mexicana ----

			private void mexican() {
				kitchen(TACO_ASADA, 1).requires(TORTILLA).requires(CHOPPED_STEAK).requires(ONION).requires(RED_SALSA)
						.unlockedBy("has_tortilla", has(TORTILLA)).save(kitchenOutput(null));
				kitchen(CHICKEN_TACO, 1).requires(TORTILLA).requires(Items.COOKED_CHICKEN).requires(LETTUCE).requires(TOMATO)
						.unlockedBy("has_tortilla", has(TORTILLA)).save(kitchenOutput(null));
				kitchen(RAW_QUESADILLA, 1).requires(TORTILLA).requires(CHEESE).unlockedBy("has_tortilla", has(TORTILLA))
						.save(kitchenOutput(null));
				cook(RAW_QUESADILLA, QUESADILLA, 0.35F);
				kitchen(RAW_TAMALE, 1).requires(CORN_HUSK).requires(CORN_DOUGH).requires(CHOPPED_STEAK).unlockedBy("has_corn_husk", has(CORN_HUSK))
						.save(kitchenOutput(null));
				cook(RAW_TAMALE, TAMALE, 0.35F);
				kitchen(POZOLE, 1).requires(CORN).requires(Items.COOKED_PORKCHOP).requires(CHILI).requires(ONION).requires(Items.BOWL)
						.requires(waterBottle).unlockedBy("has_corn", has(CORN)).save(kitchenOutput(null));
				kitchen(RAW_STUFFED_CHILI, 1).requires(CHILI).requires(CHEESE).requires(Items.EGG).unlockedBy("has_chili", has(CHILI))
						.save(kitchenOutput(null));
				cook(RAW_STUFFED_CHILI, STUFFED_CHILI, 0.35F);
				kitchen(RICE_AND_BEANS, 1).requires(COOKED_RICE).requires(COOKED_BEANS).unlockedBy("has_cooked_rice", has(COOKED_RICE))
						.save(kitchenOutput(null));
				kitchen(STRAWBERRY_WATER, 1).requires(STRAWBERRY, 3).requires(Items.SUGAR).requires(waterBottle)
						.unlockedBy("has_strawberry", has(STRAWBERRY)).save(kitchenOutput(null));
			}

			// ---- 5.3 Otras cocinas ----

			private void otherCuisines() {
				kitchen(SALAD, 1).requires(LETTUCE).requires(TOMATO).requires(ONION).requires(Items.BOWL)
						.unlockedBy("has_lettuce", has(LETTUCE)).save(kitchenOutput(null));
				kitchen(TOMATO_SOUP, 1).requires(TOMATO, 3).requires(ONION).requires(Items.BOWL).unlockedBy("has_tomato", has(TOMATO))
						.save(kitchenOutput(null));
				kitchen(BURGER, 1).requires(Items.BREAD).requires(Items.COOKED_BEEF).requires(LETTUCE).requires(TOMATO).requires(CHEESE)
						.unlockedBy("has_cheese", has(CHEESE)).save(kitchenOutput(null));
				kitchen(CHICKEN_SANDWICH, 1).requires(Items.BREAD).requires(Items.COOKED_CHICKEN).requires(LETTUCE)
						.unlockedBy("has_lettuce", has(LETTUCE)).save(kitchenOutput(null));
				// Pizza cruda (con forma): tomate-champiñón-tomate / queso-masa-queso. Al horno da el bloque de pizza.
				shaped(RecipeCategory.FOOD, RAW_PIZZA)
						.define('T', TOMATO).define('M', Ingredient.of(Items.BROWN_MUSHROOM, Items.RED_MUSHROOM)).define('C', CHEESE)
						.define('D', FLOUR_DOUGH)
						.pattern("TMT").pattern("CDC")
						.unlockedBy("has_flour_dough", has(FLOUR_DOUGH)).save(output);
				cook(RAW_PIZZA, PIZZA, 0.5F);
				kitchen(ONIGIRI, 1).requires(COOKED_RICE).requires(Items.DRIED_KELP).unlockedBy("has_cooked_rice", has(COOKED_RICE))
						.save(kitchenOutput(null));
				kitchen(SUSHI, 3).requires(COOKED_RICE).requires(Items.DRIED_KELP).requires(Items.SALMON)
						.unlockedBy("has_cooked_rice", has(COOKED_RICE)).save(kitchenOutput(null));
				kitchen(CHICKEN_RICE, 1).requires(COOKED_RICE).requires(Items.COOKED_CHICKEN).requires(ONION)
						.unlockedBy("has_cooked_rice", has(COOKED_RICE)).save(kitchenOutput(null));
				kitchen(STRAWBERRY_JAM, 1).requires(STRAWBERRY, 4).requires(Items.SUGAR).requires(Items.GLASS_BOTTLE)
						.unlockedBy("has_strawberry", has(STRAWBERRY)).save(kitchenOutput(null));
				kitchen(JAM_BREAD, 1).requires(Items.BREAD).requires(STRAWBERRY_JAM).unlockedBy("has_strawberry_jam", has(STRAWBERRY_JAM))
						.save(kitchenOutput(null));
				// Pastel de fresa: como el vanilla, con fresas arriba (leche, azúcar, huevo y trigo debajo).
				shaped(RecipeCategory.FOOD, STRAWBERRY_CAKE)
						.define('F', STRAWBERRY).define('S', Items.SUGAR).define('E', Items.EGG).define('M', Items.MILK_BUCKET)
						.define('W', Items.WHEAT)
						.pattern("FFF").pattern("SES").pattern("WMW")
						.unlockedBy("has_strawberry", has(STRAWBERRY)).save(output);
			}

			// ---- Ayudas ----

			private ShapelessRecipeBuilder kitchen(ItemLike result, int count) {
				return shapeless(RecipeCategory.FOOD, result, count);
			}

			/** Horno, ahumador y fogata (como la carne vanilla). */
			private void cook(ItemLike raw, ItemLike cooked, float xp) {
				String name = getItemName(cooked);
				SimpleCookingRecipeBuilder.smelting(Ingredient.of(raw), RecipeCategory.FOOD, net.minecraft.world.item.crafting.CookingBookCategory.FOOD,
						cooked, xp, SMELT_TIME).unlockedBy(getHasName(raw), has(raw)).save(output, name);
				SimpleCookingRecipeBuilder.smoking(Ingredient.of(raw), RecipeCategory.FOOD, cooked, xp, SMELT_TIME / 2)
						.unlockedBy(getHasName(raw), has(raw)).save(output, name + "_from_smoking");
				SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(raw), RecipeCategory.FOOD, cooked, xp, SMELT_TIME * 3)
						.unlockedBy(getHasName(raw), has(raw)).save(output, name + "_from_campfire_cooking");
			}

			/**
			 * Una salida que convierte la receta sin forma que hace el builder vanilla en {@link KitchenRecipe} (mismo
			 * formato + {@code extra_remainder}) pasando por su codec.
			 */
			private RecipeOutput kitchenOutput(ItemStackTemplate extra) {
				RecipeOutput parent = output;
				return new RecipeOutput() {
					@Override
					public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, AdvancementHolder advancement) {
						JsonElement json = ShapelessRecipe.MAP_CODEC.codec().encodeStart(ops, (ShapelessRecipe) recipe).getOrThrow();
						if (extra != null) {
							json.getAsJsonObject().add("extra_remainder", ItemStackTemplate.CODEC.encodeStart(ops, extra).getOrThrow());
						}
						KitchenRecipe kitchen = KitchenRecipe.MAP_CODEC.codec().parse(ops, json).getOrThrow();
						parent.accept(id, kitchen, advancement);
					}

					@Override
					public Advancement.Builder advancement() {
						return parent.advancement();
					}

					@Override
					public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
						return parent.lookup(key);
					}

					@Override
					@Deprecated
					public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
						return parent.listContextElements(key);
					}

					@Override
					public Identifier getRecipeIdentifier(Identifier recipeId) {
						return parent.getRecipeIdentifier(recipeId);
					}
				};
			}
		};
	}
}
