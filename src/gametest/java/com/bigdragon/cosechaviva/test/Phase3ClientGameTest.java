package com.bigdragon.cosechaviva.test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.bigdragon.cosechaviva.CosechaViva;
import com.bigdragon.cosechaviva.block.PizzaBlock;
import com.bigdragon.cosechaviva.block.SliceableFoodBlock;
import com.bigdragon.cosechaviva.block.StrawberryCakeBlock;
import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Checklist de la fase 3: cada receta del mod se puede fabricar (o cocinar) con sus ingredientes y tiene su avance de
 * desbloqueo en el libro; los recipientes vuelven bien; cada comida da los valores de la tabla de la especificación
 * y sus efectos; la pizza y el pastel de fresa se comen por rebanadas. Capturas {@code fase3-*}.
 */
@SuppressWarnings("UnstableApiUsage")
public class Phase3ClientGameTest implements FabricClientGameTest {
	private static final int Y = 150;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder()
				.adjustSettings(state -> state.setSeed("20261201"))
				.create()) {
			TestServerContext server = singleplayer.getServer();
			context.waitTicks(40);
			server.runCommand("gamemode survival @a");
			server.runCommand("time set noon");
			server.runCommand("difficulty peaceful");
			BlockPos base = server.computeOnServer(s -> {
				ServerPlayer p = player(s);
				return new BlockPos(p.getBlockX(), Y, p.getBlockZ());
			});
			server.runOnServer(s -> {
				ServerLevel level = level(s);
				for (int x = -6; x <= 6; x++) {
					for (int z = -6; z <= 6; z++) {
						level.setBlockAndUpdate(base.offset(x, -1, z), Blocks.STONE.defaultBlockState());
					}
				}
				player(s).teleportTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
			});
			context.waitTicks(10);

			recipesTest(server);
			remaindersTest(server);
			unlockTest(context, server);
			foodTest(server);
			slicesTest(context, server, base);
			screenshots(context, singleplayer, base);
		}
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().getFirst();
	}

	private static ServerLevel level(MinecraftServer s) {
		return player(s).level();
	}

	private static void check(String error) {
		if (error != null) {
			throw new AssertionError(error);
		}
	}

	/** Una pila que cumple el ingrediente (la botella de agua es una poción con contenido de agua). */
	private static ItemStack sample(Ingredient ingredient) {
		for (Holder<Item> holder : ingredient.items().toList()) {
			ItemStack stack = new ItemStack(holder);
			if (stack.is(Items.POTION)) {
				stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));
			}
			if (ingredient.test(stack)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	private static List<RecipeHolder<?>> ourRecipes(MinecraftServer s) {
		return s.getRecipeManager().getRecipes().stream()
				.filter(h -> h.id().identifier().getNamespace().equals(CosechaViva.MOD_ID)).toList();
	}

	/** Entrada de mesa de trabajo para una receta con forma o sin forma, con una pila de muestra por ingrediente. */
	private static CraftingInput inputFor(Recipe<?> recipe) {
		if (recipe instanceof ShapedRecipe shaped) {
			List<ItemStack> items = new ArrayList<>();
			for (Optional<Ingredient> ing : shaped.getIngredients()) {
				items.add(ing.map(Phase3ClientGameTest::sample).orElse(ItemStack.EMPTY));
			}
			return CraftingInput.of(shaped.getWidth(), shaped.getHeight(), items);
		}
		List<ItemStack> items = new ArrayList<>();
		for (Ingredient ing : recipe.placementInfo().ingredients()) {
			items.add(sample(ing));
		}
		while (items.size() < 9) {
			items.add(ItemStack.EMPTY);
		}
		return CraftingInput.of(3, 3, items);
	}

	// ---- Todas las recetas se pueden hacer ----

	private void recipesTest(TestServerContext server) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			List<String> out = new ArrayList<>();
			int crafting = 0, cooking = 0;
			for (RecipeHolder<?> holder : ourRecipes(s)) {
				Recipe<?> recipe = holder.value();
				if (recipe instanceof CraftingRecipe craft) {
					CraftingInput input = inputFor(craft);
					if (!craft.matches(input, level)) {
						out.add(holder.id().identifier() + " no se puede fabricar con " + input.items());
					}
					crafting++;
				} else if (recipe instanceof AbstractCookingRecipe cook) {
					ItemStack raw = sample(cook.input());
					@SuppressWarnings("unchecked")
					RecipeType<AbstractCookingRecipe> type = (RecipeType<AbstractCookingRecipe>) cook.getType();
					Optional<?> found = s.getRecipeManager().getRecipeFor(type, new SingleRecipeInput(raw), level);
					if (found.isEmpty()) {
						out.add(holder.id().identifier() + " no cocina " + raw);
					}
					cooking++;
				}
			}
			System.out.println("[cosecha-test] recetas: " + crafting + " de mesa, " + cooking + " de cocción");
			if (crafting != 28 || cooking != 24) {
				out.add("Se esperaban 28 recetas de mesa y 24 de cocción: " + crafting + " de mesa, " + cooking + " de cocción");
			}
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 3 recetas: OK");
	}

	// ---- Recipientes ----

	private void remaindersTest(TestServerContext server) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			List<String> out = new ArrayList<>();
			// receta → {resultado esperado y cantidad, lo que debe volver a la mesa}
			Map<String, Object[]> expected = new LinkedHashMap<>();
			expected.put("corn_dough", new Object[] { ModItems.CORN_DOUGH, 1, List.of(Items.GLASS_BOTTLE) });
			expected.put("corn_husk", new Object[] { ModItems.CORN_HUSK, 1, List.of(ModItems.CORN_KERNELS) });
			expected.put("cheese", new Object[] { ModItems.CHEESE, 3, List.of(Items.BUCKET) });
			expected.put("flour_dough", new Object[] { ModItems.FLOUR_DOUGH, 1, List.of(Items.GLASS_BOTTLE) });
			expected.put("red_salsa", new Object[] { ModItems.RED_SALSA, 1, List.of() });
			expected.put("cooked_rice", new Object[] { ModItems.COOKED_RICE, 1, List.of(Items.GLASS_BOTTLE) });
			expected.put("cooked_beans", new Object[] { ModItems.COOKED_BEANS, 1, List.of(Items.GLASS_BOTTLE) });
			expected.put("chopped_steak", new Object[] { ModItems.CHOPPED_STEAK, 2, List.of() });
			expected.put("taco_asada", new Object[] { ModItems.TACO_ASADA, 1, List.of(Items.BOWL) });
			expected.put("pozole", new Object[] { ModItems.POZOLE, 1, List.of(Items.GLASS_BOTTLE) });
			expected.put("rice_and_beans", new Object[] { ModItems.RICE_AND_BEANS, 1, List.of(Items.BOWL) });
			expected.put("strawberry_water", new Object[] { ModItems.STRAWBERRY_WATER, 1, List.of() });
			expected.put("salad", new Object[] { ModItems.SALAD, 1, List.of() });
			expected.put("onigiri", new Object[] { ModItems.ONIGIRI, 1, List.of(Items.BOWL) });
			expected.put("sushi", new Object[] { ModItems.SUSHI, 3, List.of(Items.BOWL) });
			expected.put("chicken_rice", new Object[] { ModItems.CHICKEN_RICE, 1, List.of() });
			expected.put("strawberry_jam", new Object[] { ModItems.STRAWBERRY_JAM, 1, List.of() });
			expected.put("jam_bread", new Object[] { ModItems.JAM_BREAD, 1, List.of(Items.GLASS_BOTTLE) });
			expected.put("strawberry_cake", new Object[] { ModItems.STRAWBERRY_CAKE, 1, List.of(Items.BUCKET) });
			expected.put("raw_pizza", new Object[] { ModItems.RAW_PIZZA, 1, List.of() });
			for (Map.Entry<String, Object[]> e : expected.entrySet()) {
				ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, CosechaViva.id(e.getKey()));
				Optional<RecipeHolder<?>> holder = s.getRecipeManager().byKey(key);
				if (holder.isEmpty() || !(holder.get().value() instanceof CraftingRecipe craft)) {
					out.add("No existe la receta " + e.getKey());
					continue;
				}
				CraftingInput input = inputFor(craft);
				ItemStack result = craft.assemble(input);
				Item want = (Item) e.getValue()[0];
				int count = (Integer) e.getValue()[1];
				if (!result.is(want) || result.getCount() != count) {
					out.add(e.getKey() + " da " + result + " (esperado " + count + " " + want + ")");
				}
				NonNullList<ItemStack> rem = craft.getRemainingItems(input);
				List<Item> back = rem.stream().filter(st -> !st.isEmpty()).map(ItemStack::getItem).sorted((a, b) -> a.toString().compareTo(b.toString())).toList();
				@SuppressWarnings("unchecked")
				List<Item> wantBack = ((List<Item>) e.getValue()[2]).stream().sorted((a, b) -> a.toString().compareTo(b.toString())).toList();
				System.out.println("[cosecha-test] " + e.getKey() + ": " + input.items().stream().filter(st -> !st.isEmpty()).map(st -> st.getItem().toString()).toList()
						+ " -> " + result + " + devuelve " + back);
				if (!back.equals(wantBack)) {
					out.add(e.getKey() + " devuelve " + back + " (esperado " + wantBack + ")");
				}
				// Y la poción que no es de agua no sirve como botella de agua.
				if (e.getKey().equals("corn_dough")) {
					List<ItemStack> items = new ArrayList<>(input.items());
					for (int i = 0; i < items.size(); i++) {
						if (items.get(i).is(Items.POTION)) {
							ItemStack other = new ItemStack(Items.POTION);
							other.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SWIFTNESS));
							items.set(i, other);
						}
					}
					if (craft.matches(CraftingInput.of(input.width(), input.height(), items), level)) {
						out.add("La masa de maíz acepta una poción de velocidad como botella de agua");
					}
				}
			}
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 3 recipientes: OK");
	}

	// ---- Libro de recetas ----

	private void unlockTest(ClientGameTestContext context, TestServerContext server) {
		String missing = server.computeOnServer(s -> {
			List<String> out = new ArrayList<>();
			for (RecipeHolder<?> holder : ourRecipes(s)) {
				Identifier id = holder.id().identifier();
				String category = holder.value() instanceof AbstractCookingRecipe || holder.value() instanceof CraftingRecipe ? "food" : "misc";
				Identifier adv = CosechaViva.id("recipes/" + category + "/" + id.getPath());
				var advancement = s.getAdvancements().get(adv);
				if (advancement == null || !advancement.value().rewards().recipes().contains(holder.id())) {
					out.add(id.getPath());
				}
			}
			return out.isEmpty() ? null : "Recetas sin avance de desbloqueo: " + out;
		});
		check(missing);
		// En vivo: al conseguir maíz se desbloquean el pozole y la masa de maíz.
		ResourceKey<Recipe<?>> pozole = ResourceKey.create(Registries.RECIPE, CosechaViva.id("pozole"));
		ResourceKey<Recipe<?>> dough = ResourceKey.create(Registries.RECIPE, CosechaViva.id("corn_dough"));
		boolean before = server.computeOnServer(s -> player(s).getRecipeBook().contains(pozole));
		server.runOnServer(s -> player(s).getInventory().add(new ItemStack(ModItems.CORN)));
		context.waitTicks(10);
		boolean after = server.computeOnServer(s -> player(s).getRecipeBook().contains(pozole) && player(s).getRecipeBook().contains(dough));
		if (before || !after) {
			throw new AssertionError("Desbloqueo del pozole al conseguir maíz: antes " + before + ", después " + after);
		}
		server.runOnServer(s -> player(s).getInventory().clearContent());
		System.out.println("[cosecha-test] fase 3 libro de recetas: OK");
	}

	// ---- Valores de comida (tabla de la especificación) ----

	private void foodTest(TestServerContext server) {
		String error = server.computeOnServer(s -> {
			ServerPlayer player = player(s);
			ServerLevel level = level(s);
			List<String> out = new ArrayList<>();
			// ítem → {hambre, saturación, recipiente devuelto (o null)}
			Map<Item, Object[]> table = new LinkedHashMap<>();
			table.put(ModItems.TOMATO, new Object[] { 2, 0.3F, null });
			table.put(ModItems.CHILI, new Object[] { 1, 0.1F, null });
			table.put(ModItems.CORN, new Object[] { 2, 0.3F, null });
			table.put(ModItems.ROASTED_CORN, new Object[] { 5, 0.6F, null });
			table.put(ModItems.POPCORN, new Object[] { 3, 0.3F, Items.BOWL });
			table.put(ModItems.ONION, new Object[] { 1, 0.2F, null });
			table.put(ModItems.LETTUCE, new Object[] { 1, 0.3F, null });
			table.put(ModItems.STRAWBERRY, new Object[] { 2, 0.2F, null });
			table.put(ModItems.ROASTED_TOMATO, new Object[] { 3, 0.5F, null });
			table.put(ModItems.TACO_ASADA, new Object[] { 8, 0.8F, null });
			table.put(ModItems.CHICKEN_TACO, new Object[] { 7, 0.8F, null });
			table.put(ModItems.QUESADILLA, new Object[] { 6, 0.7F, null });
			table.put(ModItems.TAMALE, new Object[] { 9, 0.8F, null });
			table.put(ModItems.POZOLE, new Object[] { 10, 0.9F, Items.BOWL });
			table.put(ModItems.STUFFED_CHILI, new Object[] { 6, 0.7F, null });
			table.put(ModItems.RICE_AND_BEANS, new Object[] { 9, 0.8F, Items.BOWL });
			table.put(ModItems.STRAWBERRY_WATER, new Object[] { 3, 0.3F, Items.GLASS_BOTTLE });
			table.put(ModItems.SALAD, new Object[] { 6, 0.6F, Items.BOWL });
			table.put(ModItems.TOMATO_SOUP, new Object[] { 7, 0.6F, Items.BOWL });
			table.put(ModItems.BURGER, new Object[] { 11, 0.9F, null });
			table.put(ModItems.CHICKEN_SANDWICH, new Object[] { 8, 0.7F, null });
			table.put(ModItems.ONIGIRI, new Object[] { 5, 0.6F, null });
			table.put(ModItems.SUSHI, new Object[] { 4, 0.6F, null });
			table.put(ModItems.CHICKEN_RICE, new Object[] { 10, 0.8F, Items.BOWL });
			table.put(ModItems.STRAWBERRY_JAM, new Object[] { 4, 0.3F, Items.GLASS_BOTTLE });
			table.put(ModItems.JAM_BREAD, new Object[] { 8, 0.6F, null });
			for (Map.Entry<Item, Object[]> e : table.entrySet()) {
				int nutrition = (Integer) e.getValue()[0];
				float sat = (Float) e.getValue()[1];
				Item container = (Item) e.getValue()[2];
				player.getFoodData().setFoodLevel(0);
				player.getFoodData().setSaturation(0);
				player.removeAllEffects();
				ItemStack stack = new ItemStack(e.getKey());
				ItemStack left = stack.finishUsingItem(level, player);
				int food = player.getFoodData().getFoodLevel();
				float gotSat = player.getFoodData().getSaturationLevel();
				float wantSat = Math.min(nutrition * sat * 2.0F, nutrition);
				if (food != nutrition || Math.abs(gotSat - wantSat) > 0.01F) {
					out.add(e.getKey() + ": hambre " + food + " sat " + gotSat + " (esperado " + nutrition + " / " + wantSat + ")");
				}
				if (container != null && !left.is(container)) {
					out.add(e.getKey() + " deja " + left + " (esperado " + container + ")");
				}
			}
			// Efectos.
			player.removeAllEffects();
			new ItemStack(ModItems.POZOLE).finishUsingItem(level, player);
			if (!player.hasEffect(MobEffects.REGENERATION)) {
				out.add("El pozole no da Regeneración");
			}
			new ItemStack(ModItems.STUFFED_CHILI).finishUsingItem(level, player);
			if (!player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
				out.add("El chile relleno no da Resistencia al fuego");
			}
			new ItemStack(ModItems.STRAWBERRY_WATER).finishUsingItem(level, player);
			if (!player.hasEffect(MobEffects.SPEED)) {
				out.add("El agua de fresa no da Velocidad");
			}
			player.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.HUNGER, 600));
			new ItemStack(ModItems.SALAD).finishUsingItem(level, player);
			if (player.hasEffect(MobEffects.HUNGER)) {
				out.add("La ensalada no quita el Hambre");
			}
			// Las bebidas se toman con la barra llena.
			player.getFoodData().setFoodLevel(20);
			if (!player.canEat(ModItems.STRAWBERRY_WATER.components().get(DataComponents.FOOD).canAlwaysEat())) {
				out.add("El agua de fresa no se puede tomar con la barra llena");
			}
			player.removeAllEffects();
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 3 comidas: OK");
	}

	// ---- Pizza y pastel ----

	private void slicesTest(ClientGameTestContext context, TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			ServerPlayer player = player(s);
			List<String> out = new ArrayList<>();
			for (Object[] c : new Object[][] { { ModBlocks.PIZZA, PizzaBlock.SLICES, 3, 0.5F }, { ModBlocks.STRAWBERRY_CAKE, StrawberryCakeBlock.SLICES, 3, 0.2F } }) {
				SliceableFoodBlock block = (SliceableFoodBlock) c[0];
				int slices = (Integer) c[1];
				int nutrition = (Integer) c[2];
				BlockPos pos = base.offset(2, 0, 0);
				// Colocar con el ítem.
				ItemStack item = new ItemStack(block.asItem());
				player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, item);
				player.gameMode.useItemOn(player, level, item, net.minecraft.world.InteractionHand.MAIN_HAND,
						new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0, 0.5, 0), Direction.UP, pos.below(), false));
				if (!level.getBlockState(pos).is(block)) {
					out.add(BuiltInRegistries.BLOCK.getKey(block) + " no se coloca: " + level.getBlockState(pos));
					continue;
				}
				player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				player.removeAllEffects();
				int eaten = 0;
				int foodTotal = 0;
				while (level.getBlockState(pos).is(block) && eaten < 20) {
					player.getFoodData().setFoodLevel(0);
					player.getFoodData().setSaturation(0);
					BlockState state = level.getBlockState(pos);
					state.useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
					foodTotal += player.getFoodData().getFoodLevel();
					eaten++;
				}
				if (eaten != slices || foodTotal != nutrition * slices) {
					out.add(BuiltInRegistries.BLOCK.getKey(block) + ": " + eaten + " rebanadas, " + foodTotal + " de hambre (esperado " + slices + ", "
							+ nutrition * slices + ")");
				}
				boolean absorption = player.hasEffect(MobEffects.ABSORPTION);
				if (block == ModBlocks.STRAWBERRY_CAKE && !absorption) {
					out.add("La última rebanada del pastel de fresa no da Absorción");
				}
				if (block == ModBlocks.PIZZA && absorption) {
					out.add("La pizza da Absorción");
				}
				System.out.println("[cosecha-test] " + BuiltInRegistries.BLOCK.getKey(block) + ": " + eaten + " rebanadas, " + foodTotal + " de hambre");
			}
			player.removeAllEffects();
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 3 pizza y pastel: OK");
	}

	// ---- Capturas ----

	private void screenshots(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos base) {
		TestServerContext server = singleplayer.getServer();
		server.runOnServer(s -> {
			ServerLevel level = level(s);
			for (int b = 0; b < PizzaBlock.SLICES; b++) {
				level.setBlockAndUpdate(base.offset(b - 3, 0, 2), ModBlocks.PIZZA.defaultBlockState().setValue(PizzaBlock.BITES, b));
			}
			for (int b = 0; b < StrawberryCakeBlock.SLICES; b++) {
				level.setBlockAndUpdate(base.offset(b - 3, 0, 4), ModBlocks.STRAWBERRY_CAKE.defaultBlockState().setValue(StrawberryCakeBlock.BITES, b));
			}
			ServerPlayer p = player(s);
			p.teleportTo(base.getX() + 0.5, base.getY() + 2.2, base.getZ() - 1.5);
			p.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(base.getX() + 0.5, base.getY(), base.getZ() + 3));
			p.connection.teleport(p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
		});
		server.runCommand("gamemode spectator @a");
		context.waitTicks(40);
		context.takeScreenshot("fase3-pizza-pastel");
		server.runCommand("gamemode creative @a");
		List<Item> meals = ModItems.meals();
		for (int page = 0; page * 9 < meals.size(); page++) {
			int from = page * 9;
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				p.getInventory().clearContent();
				for (int i = 0; i < 9 && from + i < meals.size(); i++) {
					p.getInventory().setItem(i, new ItemStack(meals.get(from + i)));
				}
			});
			context.waitTicks(5);
			context.takeScreenshot("fase3-comidas-" + page);
		}
		server.runOnServer(s -> {
			ServerPlayer p = player(s);
			p.getInventory().clearContent();
			List<Item> ing = ModItems.ingredients();
			for (int i = 0; i < 9 && i < ing.size(); i++) {
				p.getInventory().setItem(i, new ItemStack(ing.get(i)));
			}
		});
		context.waitTicks(5);
		context.takeScreenshot("fase3-ingredientes");
	}
}
