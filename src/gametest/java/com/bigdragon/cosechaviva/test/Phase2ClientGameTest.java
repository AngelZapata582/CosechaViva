package com.bigdragon.cosechaviva.test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.datafixers.util.Pair;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.bigdragon.cosechaviva.block.ModCropBlock;
import com.bigdragon.cosechaviva.block.StrawberryBushBlock;
import com.bigdragon.cosechaviva.block.TallCornBlock;
import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;
import com.bigdragon.cosechaviva.registry.ModWorldgen;

/**
 * Checklist de la fase 2: maíz de 2 bloques (crece, polvo de hueso en cualquier mitad, se rompe entero y suelta una
 * vez), arroz que solo crece con agua a 2 bloques, chile y frijol, los silvestres (cada feature coloca su planta,
 * los biomas tienen sus parches y en un mundo nuevo aparecen) y las semillas del pasto. Capturas {@code fase2-*}.
 */
@SuppressWarnings("UnstableApiUsage")
public class Phase2ClientGameTest implements FabricClientGameTest {
	private static final int Y = 150;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder()
				.adjustSettings(state -> state.setSeed("20261130"))
				.create()) {
			TestServerContext server = singleplayer.getServer();
			context.waitTicks(40);
			server.runCommand("gamemode creative @a");
			server.runCommand("time set noon");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule spawn_mobs false");
			BlockPos base = server.computeOnServer(s -> {
				ServerPlayer player = player(s);
				return new BlockPos(player.getBlockX(), Y, player.getBlockZ());
			});
			platform(server, base);
			context.waitTicks(10);

			plantTest(server, base);
			growthTest(context, server, base);
			cornTest(context, server, base);
			dropsTest(server, base);
			grassSeedsTest(server, base);
			wildFeatureTest(server, base);
			screenshots(context, singleplayer, base);
		}
		// Los mundos de prueba de Fabric son planos: para los biomas hace falta un mundo normal.
		try (TestSingleplayerContext singleplayer = context.worldBuilder()
				.adjustSettings(state -> {
					state.setWorldType(new WorldCreationUiState.WorldTypeEntry(state.getSettings().worldgenLoadContext()
							.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL)));
					state.setSeed("20261130");
				})
				.create()) {
			context.waitTicks(40);
			singleplayer.getServer().runCommand("gamemode spectator @a");
			singleplayer.getServer().runCommand("time set noon");
			singleplayer.getServer().runCommand("gamerule advance_time false");
			biomeTest(context, singleplayer);
		}
	}

	// ---- Utilidades ----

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

	private static void platform(TestServerContext server, BlockPos base) {
		server.runOnServer(s -> {
			ServerLevel level = level(s);
			for (int x = -12; x <= 12; x++) {
				for (int z = -12; z <= 12; z++) {
					level.setBlockAndUpdate(base.offset(x, -2, z), Blocks.STONE.defaultBlockState());
					level.setBlockAndUpdate(base.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState());
					for (int y = 0; y < 6; y++) {
						level.setBlockAndUpdate(base.offset(x, y, z), Blocks.AIR.defaultBlockState());
					}
				}
			}
		});
	}

	/** Fila de tierra de cultivo en z = row (x de 0 a length-1), con agua en x = -1. */
	private static void farmRow(ServerLevel level, BlockPos base, int row, int length) {
		for (int x = 0; x < length; x++) {
			level.setBlockAndUpdate(base.offset(x, -1, row), Blocks.FARMLAND.defaultBlockState());
			level.setBlockAndUpdate(base.offset(x, 0, row), Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(base.offset(x, 1, row), Blocks.AIR.defaultBlockState());
		}
		level.setBlockAndUpdate(base.offset(-1, -1, row), Blocks.WATER.defaultBlockState());
	}

	private static int age(BlockState state) {
		return state.getBlock() instanceof ModCropBlock c ? c.getAge(state) : -1;
	}

	private static String name(Block block) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
	}

	// ---- Plantar ----

	private void plantTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			ServerPlayer player = player(s);
			Map<Item, Block> planters = new LinkedHashMap<>();
			planters.put(ModItems.CORN_KERNELS, ModBlocks.CORN_CROP);
			planters.put(ModItems.CHILI_SEEDS, ModBlocks.CHILI_CROP);
			planters.put(ModItems.RICE_SEEDS, ModBlocks.RICE_CROP);
			planters.put(ModItems.BEANS, ModBlocks.BEAN_CROP);
			int row = -10;
			for (Map.Entry<Item, Block> e : planters.entrySet()) {
				farmRow(level, base, row, 1);
				BlockPos soil = base.offset(0, -1, row);
				ItemStack stack = new ItemStack(e.getKey());
				player.setItemInHand(InteractionHand.MAIN_HAND, stack);
				player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND,
						new BlockHitResult(Vec3.atCenterOf(soil).add(0, 0.5, 0), Direction.UP, soil, false));
				BlockState placed = level.getBlockState(soil.above());
				if (!placed.is(e.getValue()) || placed.getValue(ModCropBlock.WILD)) {
					return e.getKey() + " plantó " + placed;
				}
				level.setBlockAndUpdate(soil.above(), Blocks.AIR.defaultBlockState());
				row++;
			}
			// Un cultivo plantado (no silvestre) no sobrevive en pasto; uno silvestre sí.
			BlockPos grass = base.offset(4, 0, -10);
			if (ModBlocks.CHILI_CROP.defaultBlockState().canSurvive(level, grass)) {
				return "El chile plantado sobreviviría en pasto";
			}
			if (!((ModCropBlock) ModBlocks.CHILI_CROP).wildState().canSurvive(level, grass)) {
				return "El chile silvestre no sobreviviría en pasto";
			}
			return null;
		});
		check(error);
		System.out.println("[cosecha-test] fase 2 plantar: OK");
	}

	// ---- Crecimiento (chile, frijol, maíz; arroz con y sin agua cerca) ----

	private void growthTest(ClientGameTestContext context, TestServerContext server, BlockPos base) {
		// Filas: 0 chile, 2 frijol, 4 maíz, 6 arroz junto al agua, 8 arroz lejos del agua (hidratado desde 4 bloques).
		server.runOnServer(s -> {
			ServerLevel level = level(s);
			for (int row : new int[] { 0, 2, 4, 6 }) {
				farmRow(level, base, row, 3);
			}
			level.setBlockAndUpdate(base.offset(0, 0, 0), ModBlocks.CHILI_CROP.defaultBlockState());
			level.setBlockAndUpdate(base.offset(0, 0, 2), ModBlocks.BEAN_CROP.defaultBlockState());
			level.setBlockAndUpdate(base.offset(0, 0, 4), ModBlocks.CORN_CROP.defaultBlockState());
			level.setBlockAndUpdate(base.offset(0, 0, 6), ModBlocks.RICE_CROP.defaultBlockState());
			// Arroz seco: agua a 4 bloques (la tierra se hidrata) pero a más de 2 del arroz.
			for (int x = 0; x < 5; x++) {
				level.setBlockAndUpdate(base.offset(x, -1, 8), Blocks.FARMLAND.defaultBlockState());
			}
			level.setBlockAndUpdate(base.offset(-1, -1, 8), Blocks.WATER.defaultBlockState());
			level.setBlockAndUpdate(base.offset(3, 0, 8), ModBlocks.RICE_CROP.defaultBlockState());
		});
		server.runCommand("gamerule random_tick_speed 300");
		String state = "";
		boolean done = false;
		for (int i = 0; i < 60 && !done; i++) {
			context.waitTicks(20);
			state = server.computeOnServer(s -> {
				ServerLevel level = level(s);
				return age(level.getBlockState(base.offset(0, 0, 0))) + "," + age(level.getBlockState(base.offset(0, 0, 2))) + ","
						+ age(level.getBlockState(base.offset(0, 0, 4))) + "," + age(level.getBlockState(base.offset(0, 0, 6))) + ","
						+ age(level.getBlockState(base.offset(3, 0, 8)));
			});
			done = state.startsWith("7,7,7,7,");
		}
		server.runCommand("gamerule random_tick_speed 3");
		System.out.println("[cosecha-test] edades chile,frijol,maíz,arroz,arroz seco: " + state);
		if (!done) {
			throw new AssertionError("No maduraron chile/frijol/maíz/arroz con agua en 60 s: " + state);
		}
		if (!state.endsWith(",0")) {
			throw new AssertionError("El arroz lejos del agua creció: " + state);
		}
		String corn = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			BlockState upper = level.getBlockState(base.offset(0, 1, 4));
			return upper.is(ModBlocks.CORN_CROP) && TallCornBlock.isUpper(upper) && age(upper) == 7 ? null
					: "El maíz maduro no tiene mitad de arriba: " + upper;
		});
		check(corn);
		System.out.println("[cosecha-test] fase 2 crecimiento: OK");
	}

	// ---- Maíz: polvo de hueso por arriba, romper por arriba ----

	private void cornTest(ClientGameTestContext context, TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			farmRow(level, base, 10, 1);
			BlockPos lower = base.offset(0, 0, 10);
			level.setBlockAndUpdate(lower, ((ModCropBlock) ModBlocks.CORN_CROP).getStateForAge(4));
			level.setBlockAndUpdate(lower.above(), ((ModCropBlock) ModBlocks.CORN_CROP).getStateForAge(4)
					.setValue(TallCornBlock.HALF, DoubleBlockHalf.UPPER));
			int uses = 0;
			while (age(level.getBlockState(lower)) < 7 && uses < 10) {
				BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, lower.above());
				uses++;
			}
			if (age(level.getBlockState(lower)) != 7 || age(level.getBlockState(lower.above())) != 7) {
				return "Polvo de hueso en la mitad de arriba: abajo " + level.getBlockState(lower) + ", arriba " + level.getBlockState(lower.above());
			}
			// Bajo un bloque sólido no pasa de la etapa 3.
			farmRow(level, base, 11, 1);
			BlockPos capped = base.offset(0, 0, 11);
			level.setBlockAndUpdate(capped, ModBlocks.CORN_CROP.defaultBlockState());
			level.setBlockAndUpdate(capped.above(), Blocks.STONE.defaultBlockState());
			for (int i = 0; i < 10; i++) {
				BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, capped);
			}
			if (age(level.getBlockState(capped)) != 3 || !level.getBlockState(capped.above()).is(Blocks.STONE)) {
				return "Maíz bajo piedra: " + level.getBlockState(capped) + " / " + level.getBlockState(capped.above());
			}
			// Romper la mitad de arriba en supervivencia: desaparecen las dos y el loot sale una vez.
			ServerPlayer player = player(s);
			player.setGameMode(GameType.SURVIVAL);
			player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			player.teleportTo(lower.getX() + 2.5, lower.getY(), lower.getZ() + 0.5);
			player.gameMode.destroyBlock(lower.above());
			player.setGameMode(GameType.CREATIVE);
			if (!level.getBlockState(lower).isAir() || !level.getBlockState(lower.above()).isAir()) {
				return "Tras romper la mitad de arriba quedó: " + level.getBlockState(lower) + " / " + level.getBlockState(lower.above());
			}
			return null;
		});
		check(error);
		context.waitTicks(5);
		String drops = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			BlockPos lower = base.offset(0, 0, 10);
			int cobs = 0;
			int kernels = 0;
			for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(lower).inflate(3))) {
				if (e.getItem().is(ModItems.CORN)) {
					cobs += e.getItem().getCount();
				} else if (e.getItem().is(ModItems.CORN_KERNELS)) {
					kernels += e.getItem().getCount();
				}
			}
			return cobs + "," + kernels;
		});
		server.runCommand("kill @e[type=item]");
		int cobs = Integer.parseInt(drops.split(",")[0]);
		int kernels = Integer.parseInt(drops.split(",")[1]);
		System.out.println("[cosecha-test] maíz roto por arriba: " + cobs + " mazorcas, " + kernels + " granos");
		if (cobs < 1 || cobs > 2 || kernels > 2) {
			throw new AssertionError("El maíz roto por arriba soltó " + cobs + " mazorcas y " + kernels + " granos (esperado 1–2 y 0–2)");
		}
		System.out.println("[cosecha-test] fase 2 maíz: OK");
	}

	// ---- Drops ----

	private void dropsTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			BlockPos pos = base.offset(8, 0, -10);
			level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
			StringBuilder err = new StringBuilder();
			ModCropBlock corn = (ModCropBlock) ModBlocks.CORN_CROP;
			range(err, level, pos, ((ModCropBlock) ModBlocks.CHILI_CROP).getStateForAge(7), ModItems.CHILI, 1, 3, ModItems.CHILI_SEEDS, 0, 1);
			range(err, level, pos, ((ModCropBlock) ModBlocks.RICE_CROP).getStateForAge(7), ModItems.RICE, 1, 2, ModItems.RICE_SEEDS, 0, 2);
			range(err, level, pos, ((ModCropBlock) ModBlocks.BEAN_CROP).getStateForAge(7), ModItems.BEANS, 2, 4, null, 0, 0);
			range(err, level, pos, ((ModCropBlock) ModBlocks.BEAN_CROP).getStateForAge(2), ModItems.BEANS, 1, 1, null, 0, 0);
			range(err, level, pos, corn.getStateForAge(7), ModItems.CORN, 1, 2, ModItems.CORN_KERNELS, 0, 2);
			range(err, level, pos, corn.getStateForAge(2), ModItems.CORN_KERNELS, 1, 1, ModItems.CORN, 0, 0);
			// La mitad de arriba no suelta nada por sí misma.
			BlockState upper = corn.getStateForAge(7).setValue(TallCornBlock.HALF, DoubleBlockHalf.UPPER);
			if (Block.getDrops(upper, level, pos, null).stream().anyMatch(st -> !st.isEmpty())) {
				err.append("La mitad de arriba del maíz suelta loot; ");
			}
			return err.isEmpty() ? null : err.toString();
		});
		check(error);
		System.out.println("[cosecha-test] fase 2 drops: OK");
	}

	private static void range(StringBuilder err, ServerLevel level, BlockPos pos, BlockState state, Item a, int aMin, int aMax,
			Item b, int bMin, int bMax) {
		int aLow = Integer.MAX_VALUE, aHigh = 0, bLow = Integer.MAX_VALUE, bHigh = 0;
		for (int i = 0; i < 40; i++) {
			int na = 0, nb = 0;
			for (ItemStack stack : Block.getDrops(state, level, pos, null)) {
				if (stack.isEmpty()) {
					continue;
				}
				if (stack.is(a)) {
					na += stack.getCount();
				} else if (b != null && stack.is(b)) {
					nb += stack.getCount();
				} else {
					err.append(state).append(" suelta ").append(stack).append("; ");
				}
			}
			aLow = Math.min(aLow, na);
			aHigh = Math.max(aHigh, na);
			bLow = Math.min(bLow, nb);
			bHigh = Math.max(bHigh, nb);
		}
		System.out.println("[cosecha-test] " + state + " -> " + a + " " + aLow + "–" + aHigh + (b != null ? ", " + b + " " + bLow + "–" + bHigh : ""));
		if (aLow < aMin || aHigh > aMax || (b != null && (bLow < bMin || bHigh > bMax))) {
			err.append(state).append(" fuera de rango; ");
		}
	}

	// ---- Semillas del pasto ----

	private void grassSeedsTest(TestServerContext server, BlockPos base) {
		String result = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			BlockPos pos = base.offset(10, 0, -10);
			BlockState grass = Blocks.SHORT_GRASS.defaultBlockState();
			level.setBlockAndUpdate(pos, grass);
			Map<Item, Integer> counts = new LinkedHashMap<>();
			for (Item seed : List.of(ModItems.TOMATO_SEEDS, ModItems.LETTUCE_SEEDS, ModItems.CHILI_SEEDS, ModItems.RICE_SEEDS)) {
				counts.put(seed, 0);
			}
			int rolls = 3000;
			for (int i = 0; i < rolls; i++) {
				for (ItemStack stack : Block.getDrops(grass, level, pos, null)) {
					counts.computeIfPresent(stack.getItem(), (k, v) -> v + stack.getCount());
				}
			}
			level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
			return counts.toString();
		});
		System.out.println("[cosecha-test] semillas en " + 3000 + " pastos: " + result);
		// 2 % de 3000 = 60 de media; se acepta 25–110.
		for (String part : result.replaceAll("[{}]", "").split(", ")) {
			int n = Integer.parseInt(part.substring(part.indexOf('=') + 1));
			if (n < 25 || n > 110) {
				throw new AssertionError("Semillas del pasto fuera de lo esperado: " + result);
			}
		}
		System.out.println("[cosecha-test] fase 2 pasto: OK");
	}

	// ---- Features silvestres ----

	private void wildFeatureTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			var features = level.registryAccess().lookupOrThrow(Registries.FEATURE);
			List<String> out = new ArrayList<>();
			int x = -10;
			for (ModWorldgen.Patch patch : ModWorldgen.PATCHES) {
				BlockPos pos = base.offset(x, 0, 12);
				Block soil = patch.name().contains("desert") ? Blocks.SAND : Blocks.GRASS_BLOCK;
				level.setBlockAndUpdate(pos.below(), soil.defaultBlockState());
				if (patch.nearWater()) {
					level.setBlockAndUpdate(pos.below().south(), Blocks.WATER.defaultBlockState());
				}
				Feature feature = features.getOrThrow(patch.featureKey()).value();
				boolean placed = feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), pos);
				BlockState state = level.getBlockState(pos);
				if (!placed || !state.is(patch.block())) {
					out.add(patch.name() + " no colocó la planta (" + state + ")");
				} else if (state.getBlock() instanceof ModCropBlock c && (!state.getValue(ModCropBlock.WILD) || !c.isMaxAge(state))) {
					out.add(patch.name() + " colocó " + state);
				} else if (state.is(ModBlocks.STRAWBERRY_BUSH) && state.getValue(StrawberryBushBlock.AGE) != 3) {
					out.add(patch.name() + " colocó " + state);
				}
				if (patch.block() == ModBlocks.CORN_CROP && !level.getBlockState(pos.above()).is(ModBlocks.CORN_CROP)) {
					out.add("El maíz silvestre no tiene mitad de arriba");
				}
				x += 2;
			}
			// Sin agua cerca, los que la necesitan no se colocan.
			BlockPos dry = base.offset(10, 0, 8);
			level.setBlockAndUpdate(dry.below(), Blocks.GRASS_BLOCK.defaultBlockState());
			ModWorldgen.Patch rice = ModWorldgen.PATCHES.stream().filter(p -> p.name().equals("wild_rice")).findFirst().orElseThrow();
			if (features.getOrThrow(rice.featureKey()).value().place(level, level.getChunkSource().getGenerator(), level.getRandom(), dry)) {
				out.add("El arroz silvestre se colocó sin agua cerca");
			}
			// Cada bioma de la lista tiene su parche.
			var biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
			var placed = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
			for (ModWorldgen.Patch patch : ModWorldgen.PATCHES) {
				Holder<PlacedFeature> holder = placed.getOrThrow(patch.placedKey());
				for (ResourceKey<Biome> biome : patch.biomes()) {
					boolean has = biomes.getOrThrow(biome).value().getGenerationSettings().features().stream()
							.anyMatch((HolderSet<PlacedFeature> set) -> set.contains(holder));
					if (!has) {
						out.add(biome.identifier() + " no tiene " + patch.name());
					}
				}
			}
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] fase 2 features silvestres: OK");
	}

	// ---- En un mundo de verdad ----

	/**
	 * Busca cada bioma de los parches, genera los chunks de alrededor y cuenta las plantas silvestres. Cada cultivo
	 * debe aparecer al menos una vez en conjunto.
	 */
	private void biomeTest(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		TestServerContext server = singleplayer.getServer();
		List<ResourceKey<Biome>> toVisit = List.of(Biomes.PLAINS, Biomes.FOREST, Biomes.SAVANNA, Biomes.SWAMP, Biomes.JUNGLE,
				Biomes.TAIGA, Biomes.FLOWER_FOREST);
		Map<Block, Integer> found = new LinkedHashMap<>();
		Map<Block, BlockPos> example = new LinkedHashMap<>();
		for (ResourceKey<Biome> biome : toVisit) {
			BlockPos center = server.computeOnServer(s -> {
				ServerLevel level = level(s);
				Pair<BlockPos, Holder<Biome>> at = level.findClosestBiome3d(h -> h.is(biome), player(s).blockPosition(), 6400, 32, 64);
				return at == null ? null : at.getFirst();
			});
			if (center == null) {
				System.out.println("[cosecha-test] no se encontró " + biome.identifier());
				continue;
			}
			Map<Block, BlockPos> here = server.computeOnServer(s -> scan(level(s), center, 7));
			here.forEach((block, pos) -> {
				found.merge(block, 1, Integer::sum);
				example.putIfAbsent(block, pos);
			});
			System.out.println("[cosecha-test] " + biome.identifier() + " en " + center.toShortString() + ": "
					+ here.keySet().stream().map(Phase2ClientGameTest::name).toList());
			context.waitTicks(1);
		}
		System.out.println("[cosecha-test] silvestres encontrados: " + found.keySet().stream().map(Phase2ClientGameTest::name).toList());
		// Foto de un parche de maíz si hubo.
		BlockPos corn = example.get(ModBlocks.CORN_CROP);
		if (corn != null) {
			server.runCommand("gamemode spectator @a");
			look(singleplayer, corn, 4, 4, -5, 0, 1, 0);
			context.waitTicks(60);
			context.takeScreenshot("fase2-maiz-silvestre");
		}
		List<String> missing = new ArrayList<>();
		for (Block block : List.of(ModBlocks.TOMATO_CROP, ModBlocks.CHILI_CROP, ModBlocks.CORN_CROP, ModBlocks.BEAN_CROP,
				ModBlocks.RICE_CROP, ModBlocks.ONION_CROP, ModBlocks.LETTUCE_CROP, ModBlocks.STRAWBERRY_BUSH)) {
			if (!found.containsKey(block)) {
				missing.add(name(block));
			}
		}
		if (!missing.isEmpty()) {
			throw new AssertionError("No aparecieron silvestres de: " + missing);
		}
		System.out.println("[cosecha-test] fase 2 biomas: OK");
	}

	/** Genera los chunks a {@code radius} chunks de {@code center} y devuelve un ejemplo de cada planta silvestre. */
	private static Map<Block, BlockPos> scan(ServerLevel level, BlockPos center, int radius) {
		Map<Block, BlockPos> out = new LinkedHashMap<>();
		int ccx = center.getX() >> 4;
		int ccz = center.getZ() >> 4;
		for (int cx = ccx - radius; cx <= ccx + radius; cx++) {
			for (int cz = ccz - radius; cz <= ccz + radius; cz++) {
				LevelChunk chunk = level.getChunk(cx, cz);
				for (int x = 0; x < 16; x++) {
					for (int z = 0; z < 16; z++) {
						int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
						for (int y = top - 2; y <= top + 1; y++) {
							BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + x, y, chunk.getPos().getMinBlockZ() + z);
							BlockState state = chunk.getBlockState(pos);
							Block block = state.getBlock();
							boolean wild = (state.hasProperty(ModCropBlock.WILD) && state.getValue(ModCropBlock.WILD))
									|| block == ModBlocks.STRAWBERRY_BUSH;
							if (wild) {
								out.putIfAbsent(block, pos);
							}
						}
					}
				}
			}
		}
		return out;
	}

	// ---- Capturas ----

	private void screenshots(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos base) {
		TestServerContext server = singleplayer.getServer();
		platform(server, base);
		server.runOnServer(s -> {
			ServerLevel level = level(s);
			Block[] crops = { ModBlocks.CORN_CROP, ModBlocks.CHILI_CROP, ModBlocks.RICE_CROP, ModBlocks.BEAN_CROP };
			for (int i = 0; i < crops.length; i++) {
				int row = i * 2;
				farmRow(level, base, row, 8);
				ModCropBlock crop = (ModCropBlock) crops[i];
				for (int a = 0; a <= 7; a++) {
					BlockState state = crop.getStateForAge(a);
					level.setBlockAndUpdate(base.offset(a, 0, row), state);
					if (crop == ModBlocks.CORN_CROP && a >= TallCornBlock.TALL_AGE) {
						level.setBlockAndUpdate(base.offset(a, 1, row), state.setValue(TallCornBlock.HALF, DoubleBlockHalf.UPPER));
					}
				}
			}
		});
		server.runCommand("gamemode spectator @a");
		look(singleplayer, base, 3.5, 4.5, -5, 3.5, 0.5, 3);
		context.waitTicks(40);
		context.takeScreenshot("fase2-etapas");
		look(singleplayer, base, 3.5, 2.2, -2.2, 3.5, 1, 0.5);
		context.waitTicks(20);
		context.takeScreenshot("fase2-maiz-cerca");
		look(singleplayer, base, 3.5, 1.8, 3.6, 3.5, 0.3, 6.5);
		context.waitTicks(20);
		context.takeScreenshot("fase2-arroz-frijol");
		server.runCommand("gamemode creative @a");
		server.runOnServer(s -> {
			ServerPlayer p = player(s);
			int slot = 0;
			for (Item item : List.of(ModItems.CORN_KERNELS, ModItems.CORN, ModItems.CHILI_SEEDS, ModItems.CHILI,
					ModItems.RICE_SEEDS, ModItems.RICE, ModItems.BEANS)) {
				p.getInventory().setItem(slot++, new ItemStack(item, 16));
			}
		});
		context.waitTicks(10);
		context.takeScreenshot("fase2-hotbar");
	}

	private static void look(TestSingleplayerContext singleplayer, BlockPos base, double dx, double dy, double dz, double tx, double ty, double tz) {
		singleplayer.getServer().runOnServer(s -> {
			ServerPlayer player = player(s);
			player.teleportTo(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
			player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(base.getX() + tx, base.getY() + ty, base.getZ() + tz));
			player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
		});
	}
}
