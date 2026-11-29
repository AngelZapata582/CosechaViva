package com.bigdragon.cosechaviva.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.bigdragon.cosechaviva.CosechaViva;
import com.bigdragon.cosechaviva.event.LootModifiers;
import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Checklist de la fase 4: comercio del granjero (2 semillas del mod en aprendiz) y del comerciante errante, semillas
 * en cofres de aldea, comida de animales, tags {@code c:}, aldeanos que cosechan y plantan los cultivos nuevos, y una
 * partida en un servidor dedicado con un cliente conectado (que recibe los registros y recetas del mod).
 */
@SuppressWarnings("UnstableApiUsage")
public class Phase4ClientGameTest implements FabricClientGameTest {
	private static final int Y = 150;

	private static final Set<Item> MOD_SEEDS = Set.of(ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CORN_KERNELS,
			ModItems.CHILI_SEEDS, ModItems.RICE_SEEDS, ModItems.ONION, ModItems.BEANS);

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder()
				.adjustSettings(state -> state.setSeed("20261202"))
				.create()) {
			TestServerContext server = singleplayer.getServer();
			context.waitTicks(40);
			server.runCommand("time set noon");
			BlockPos base = server.computeOnServer(s -> {
				ServerPlayer p = player(s);
				return new BlockPos(p.getBlockX(), Y, p.getBlockZ());
			});
			server.runOnServer(s -> {
				ServerLevel level = level(s);
				for (int x = -10; x <= 10; x++) {
					for (int z = -10; z <= 10; z++) {
						level.setBlockAndUpdate(base.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState());
						for (int y = 0; y < 4; y++) {
							level.setBlockAndUpdate(base.offset(x, y, z), Blocks.AIR.defaultBlockState());
						}
					}
				}
			});
			farmerTradesTest(server, base);
			wanderingTraderTest(server, base);
			chestLootTest(server, base);
			animalsAndTagsTest(server, base);
			villagerFarmingTest(context, server, base);
		}
		dedicatedServerTest(context);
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

	// ---- Granjero ----

	private void farmerTradesTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			List<String> out = new ArrayList<>();
			for (int i = 0; i < 12; i++) {
				Villager v = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
				v.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0, 0);
				v.setNoAi(true);
				level.addFreshEntity(v);
				// Directamente aprendiz: getOffers genera los comercios de ese nivel (vanilla + los nuestros).
				v.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.FARMER).withLevel(2));
				List<MerchantOffer> offers = v.getOffers();
				long ours = offers.stream().filter(o -> MOD_SEEDS.contains(o.getResult().getItem())).count();
				long vanilla = offers.size() - ours;
				if (ours != 2 || vanilla != 2) {
					out.add("Granjero aprendiz con " + vanilla + " ofertas vanilla y " + ours + " de semillas: "
							+ offers.stream().map(o -> o.getCostA() + " -> " + o.getResult()).toList());
				}
				if (i == 0) {
					System.out.println("[cosecha-test] granjero aprendiz: " + offers.stream().map(o -> o.getCostA() + " -> " + o.getResult()).toList());
				}
				// Un granjero novato (nivel 1) no tiene semillas del mod.
				Villager novice = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
				novice.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0, 0);
				novice.setNoAi(true);
				level.addFreshEntity(novice);
				novice.setVillagerData(novice.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.FARMER).withLevel(1));
				if (novice.getOffers().stream().anyMatch(o -> MOD_SEEDS.contains(o.getResult().getItem()))) {
					out.add("Un granjero novato vende semillas del mod");
				}
				v.discard();
				novice.discard();
			}
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 4 granjero: OK");
	}

	// ---- Comerciante errante ----

	private void wanderingTraderTest(TestServerContext server, BlockPos base) {
		int[] counts = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			int strawberries = 0, kernels = 0;
			for (int i = 0; i < 40; i++) {
				WanderingTrader t = EntityTypes.WANDERING_TRADER.create(level, EntitySpawnReason.COMMAND);
				t.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0, 0);
				t.setNoAi(true);
				level.addFreshEntity(t);
				for (MerchantOffer o : t.getOffers()) {
					if (o.getResult().is(ModItems.STRAWBERRY)) {
						strawberries++;
					} else if (o.getResult().is(ModItems.CORN_KERNELS)) {
						kernels++;
					}
				}
				t.discard();
			}
			return new int[] { strawberries, kernels };
		});
		System.out.println("[cosecha-test] 40 comerciantes errantes: " + counts[0] + " ofrecen fresas, " + counts[1] + " granos de maíz");
		if (counts[0] == 0 || counts[1] == 0) {
			throw new AssertionError("Ningún comerciante errante de 40 ofreció fresas o granos de maíz");
		}
		System.out.println("[cosecha-test] fase 4 comerciante errante: OK");
	}

	// ---- Cofres de aldea ----

	private void chestLootTest(TestServerContext server, BlockPos base) {
		String result = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			StringBuilder sb = new StringBuilder();
			for (var key : LootModifiers.VILLAGE_HOUSES) {
				LootTable table = s.reloadableRegistries().getLootTable(key);
				int withSeeds = 0;
				int rolls = 400;
				for (int i = 0; i < rolls; i++) {
					LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(base))
							.create(LootContextParamSets.CHEST);
					List<ItemStack> items = table.getRandomItems(params, level.getRandom());
					if (items.stream().anyMatch(st -> MOD_SEEDS.contains(st.getItem()) || st.is(ModItems.STRAWBERRY))) {
						withSeeds++;
					}
				}
				sb.append(key.identifier().getPath()).append('=').append(withSeeds).append(' ');
				// 25 % de 400 = 100; se acepta 60–145.
				if (withSeeds < 60 || withSeeds > 145) {
					sb.append("FUERA ");
				}
			}
			return sb.toString();
		});
		System.out.println("[cosecha-test] cofres con semillas (de 400): " + result);
		if (result.contains("FUERA")) {
			throw new AssertionError("Semillas en cofres de aldea fuera de lo esperado: " + result);
		}
		System.out.println("[cosecha-test] fase 4 cofres: OK");
	}

	// ---- Animales y tags ----

	private void animalsAndTagsTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			List<String> out = new ArrayList<>();
			var chicken = EntityTypes.CHICKEN.create(level, EntitySpawnReason.COMMAND);
			var pig = EntityTypes.PIG.create(level, EntitySpawnReason.COMMAND);
			var fox = EntityTypes.FOX.create(level, EntitySpawnReason.COMMAND);
			for (Item seed : List.of(ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CORN_KERNELS, ModItems.CHILI_SEEDS, ModItems.RICE_SEEDS)) {
				if (!chicken.isFood(new ItemStack(seed))) {
					out.add("La gallina no come " + seed);
				}
			}
			for (Item food : List.of(ModItems.CORN, ModItems.TOMATO)) {
				if (!pig.isFood(new ItemStack(food))) {
					out.add("El cerdo no come " + food);
				}
			}
			if (!fox.isFood(new ItemStack(ModItems.STRAWBERRY))) {
				out.add("El zorro no come fresas");
			}
			// Cría real: dos gallinas con semillas de tomate entran en celo.
			chicken.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0, 0);
			level.addFreshEntity(chicken);
			ServerPlayer p = player(s);
			p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.TOMATO_SEEDS, 4));
			chicken.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
			if (!chicken.isInLove()) {
				out.add("La gallina no entra en celo con semillas de tomate");
			}
			chicken.discard();
			// Tags convencionales.
			check(out, ModItems.TOMATO, "crops/tomato");
			check(out, ModItems.TOMATO, "crops");
			check(out, ModItems.CORN, "crops/corn");
			check(out, ModItems.BEANS, "crops/bean");
			check(out, ModItems.STRAWBERRY, "crops/strawberry");
			check(out, ModItems.TOMATO_SEEDS, "seeds/tomato");
			check(out, ModItems.CORN_KERNELS, "seeds");
			check(out, ModItems.POZOLE, "foods");
			check(out, ModItems.POZOLE, "foods/soup");
			check(out, ModItems.STRAWBERRY, "foods/fruit");
			check(out, ModItems.PIZZA, "foods/edible_when_placed");
			check(out, ModItems.STRAWBERRY_WATER, "drinks");
			if (new ItemStack(ModItems.RICE).is(tag("foods"))) {
				out.add("El arroz crudo está en c:foods");
			}
			// Aldeanos.
			for (Item seed : MOD_SEEDS) {
				if (!new ItemStack(seed).is(ItemTags.VILLAGER_PLANTABLE_SEEDS)) {
					out.add(seed + " no está en villager_plantable_seeds");
				}
			}
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 4 animales y tags: OK");
	}

	private static TagKey<Item> tag(String path) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
	}

	private static void check(List<String> out, Item item, String path) {
		if (!new ItemStack(item).is(tag(path))) {
			out.add(item + " no está en c:" + path);
		}
	}

	// ---- Aldeano granjero cosecha y planta ----

	/**
	 * Un granjero con su compostador junto a un huerto de tomates maduros: los cosecha (y vuelve a plantar con las
	 * semillas que recoge). Se da por bueno si cosecha al menos un tomate maduro y planta al menos un cultivo del mod.
	 */
	private void villagerFarmingTest(ClientGameTestContext context, TestServerContext server, BlockPos base) {
		Villager farmer = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			for (int x = 2; x <= 6; x++) {
				for (int z = -2; z <= 2; z++) {
					level.setBlockAndUpdate(base.offset(x, -1, z), Blocks.FARMLAND.defaultBlockState());
					level.setBlockAndUpdate(base.offset(x, 0, z), ((CropBlock) ModBlocks.TOMATO_CROP).getStateForAge(7));
				}
			}
			level.setBlockAndUpdate(base.offset(4, -1, 3), Blocks.WATER.defaultBlockState());
			level.setBlockAndUpdate(base.offset(0, 0, 0), Blocks.COMPOSTER.defaultBlockState());
			Villager v = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
			v.snapTo(base.getX() + 1.5, base.getY(), base.getZ() + 0.5, 0, 0);
			v.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.FARMER).withLevel(1));
			v.setPersistenceRequired();
			level.addFreshEntity(v);
			return v;
		});
		server.runCommand("time set 2000");
		boolean harvested = false;
		boolean planted = false;
		for (int i = 0; i < 120 && !(harvested && planted); i++) {
			context.waitTicks(20);
			int[] state = server.computeOnServer(s -> {
				ServerLevel level = level(s);
				int mature = 0, young = 0;
				for (int x = 2; x <= 6; x++) {
					for (int z = -2; z <= 2; z++) {
						BlockState b = level.getBlockState(base.offset(x, 0, z));
						if (b.is(ModBlocks.TOMATO_CROP)) {
							if (((CropBlock) ModBlocks.TOMATO_CROP).isMaxAge(b)) {
								mature++;
							} else {
								young++;
							}
						}
					}
				}
				return new int[] { mature, young };
			});
			harvested |= state[0] < 25;
			planted |= state[1] > 0;
			if (i % 15 == 0) {
				System.out.println("[cosecha-test] huerto: " + state[0] + " maduros, " + state[1] + " recién plantados; inventario: "
						+ server.computeOnServer(s -> farmer.getInventory().getItems().stream().filter(st -> !st.isEmpty()).map(ItemStack::toString).toList()));
			}
		}
		System.out.println("[cosecha-test] aldeano: cosechó " + harvested + ", plantó " + planted);
		if (!harvested || !planted) {
			throw new AssertionError("El aldeano granjero no cosechó (" + harvested + ") o no plantó (" + planted + ") tomates en 2 min");
		}
		System.out.println("[cosecha-test] fase 4 aldeano granjero: OK");
	}

	// ---- Servidor dedicado ----

	/**
	 * El servidor dedicado de prueba corre en la carpeta de los tests ({@code build/run/clientGameTest}) y exige
	 * haber aceptado el EULA de Minecraft ({@code eula=true} en su {@code eula.txt}). Aceptarlo es decisión de Angel:
	 * sin él, esta parte se salta con un aviso.
	 */
	private static boolean eulaAccepted() {
		try {
			java.nio.file.Path eula = java.nio.file.Path.of("eula.txt");
			// Aceptado en gradle.properties (accept_minecraft_eula=true): la carpeta de pruebas se limpia en cada
			// ejecución, así que el archivo se vuelve a escribir aquí.
			if (Boolean.getBoolean("cosechaviva.acceptEula")) {
				java.nio.file.Files.writeString(eula, "# Aceptado por Angel en gradle.properties (https://aka.ms/MinecraftEULA)\neula=true\n");
			}
			return java.nio.file.Files.exists(eula) && java.nio.file.Files.readString(eula).contains("eula=true");
		} catch (java.io.IOException e) {
			return false;
		}
	}

	private void dedicatedServerTest(ClientGameTestContext context) {
		if (!eulaAccepted()) {
			System.out.println("[cosecha-test] fase 4 servidor dedicado: SALTADO (falta aceptar el EULA en "
					+ java.nio.file.Path.of("eula.txt").toAbsolutePath() + ")");
			return;
		}
		try (TestDedicatedServerContext server = context.worldBuilder().createServer()) {
			try (TestDedicatedServerConnection connection = server.connect()) {
				connection.waitForChunksRender();
				server.runCommand("give @a cosechaviva:pozole");
				server.runCommand("give @a cosechaviva:corn_kernels 4");
				context.waitTicks(20);
				connection.waitForClientboundPackets();
				// El cliente conoce los ítems del mod y recibió la receta propia (cosechaviva:kitchen) sin desconectarse.
				boolean clientHasItems = context.computeOnClient(c -> c.player != null
						&& c.player.getInventory().contains(new ItemStack(ModItems.POZOLE))
						&& c.player.getInventory().contains(new ItemStack(ModItems.CORN_KERNELS)));
				boolean serverHasRecipe = server.computeOnServer(s -> s.getRecipeManager()
						.byKey(net.minecraft.resources.ResourceKey.create(Registries.RECIPE, CosechaViva.id("pozole"))).isPresent());
				// Plantar y cosechar en el servidor dedicado.
				String farm = server.computeOnServer(s -> {
					ServerPlayer p = player(s);
					ServerLevel level = p.level();
					BlockPos pos = p.blockPosition().offset(2, 0, 0);
					level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
					level.setBlockAndUpdate(pos, ((CropBlock) ModBlocks.CORN_CROP).getStateForAge(7));
					level.setBlockAndUpdate(pos.above(), ((CropBlock) ModBlocks.CORN_CROP).getStateForAge(7)
							.setValue(com.bigdragon.cosechaviva.block.TallCornBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
					return level.getBlockState(pos.above()).is(ModBlocks.CORN_CROP) ? null : "No se pudo poner maíz en el servidor dedicado";
				});
				context.waitTicks(20);
				context.takeScreenshot("fase4-servidor-dedicado");
				System.out.println("[cosecha-test] servidor dedicado: cliente con ítems " + clientHasItems + ", receta " + serverHasRecipe);
				if (!clientHasItems || !serverHasRecipe || farm != null) {
					throw new AssertionError("Servidor dedicado: ítems en el cliente " + clientHasItems + ", receta " + serverHasRecipe + ", " + farm);
				}
			}
		}
		System.out.println("[cosecha-test] fase 4 servidor dedicado: OK");
	}
}
