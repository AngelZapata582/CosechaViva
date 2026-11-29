package com.bigdragon.cosechaviva.test;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.bigdragon.cosechaviva.block.StrawberryBushBlock;
import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModItems;

/**
 * Checklist de la fase 1 en un mundo real: cada cultivo se planta con su ítem, crece solo, acepta polvo de hueso,
 * suelta lo correcto (maduro y sin madurar) y sus ítems se compostan. El arbusto de fresas se cosecha con clic
 * derecho y vuelve a la etapa 1. Deja capturas {@code cosecha-*} con todas las etapas.
 */
@SuppressWarnings("UnstableApiUsage")
public class Phase1ClientGameTest implements FabricClientGameTest {
	private static final int Y = 150;

	private record Crop(Block block, Item planter, int maxAge, Block soil) {
	}

	private static List<Crop> crops() {
		return List.of(
				new Crop(ModBlocks.TOMATO_CROP, ModItems.TOMATO_SEEDS, 7, Blocks.FARMLAND),
				new Crop(ModBlocks.ONION_CROP, ModItems.ONION, 3, Blocks.FARMLAND),
				new Crop(ModBlocks.LETTUCE_CROP, ModItems.LETTUCE_SEEDS, 3, Blocks.FARMLAND),
				new Crop(ModBlocks.STRAWBERRY_BUSH, ModItems.STRAWBERRY, 3, Blocks.GRASS_BLOCK));
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder()
				.adjustSettings(state -> state.setSeed("20261129"))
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
			bonemealTest(server, base);
			dropsTest(server, base);
			strawberryHarvestTest(context, server, base);
			compostTest(server, base);
			screenshots(context, singleplayer, base);
		}
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().getFirst();
	}

	private static ServerLevel level(MinecraftServer s) {
		return player(s).level();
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

	/** Fila de suelo para el cultivo {@code i} en z = row, con agua al lado para hidratar la tierra de cultivo. */
	private static void soilRow(ServerLevel level, BlockPos base, Crop crop, int row, int length) {
		for (int x = 0; x < length; x++) {
			level.setBlockAndUpdate(base.offset(x, -1, row), crop.soil().defaultBlockState());
			level.setBlockAndUpdate(base.offset(x, 0, row), Blocks.AIR.defaultBlockState());
		}
		level.setBlockAndUpdate(base.offset(-1, -1, row), Blocks.WATER.defaultBlockState());
	}

	// ---- Plantar con el ítem ----

	private void plantTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			ServerPlayer player = player(s);
			int row = -6;
			for (Crop crop : crops()) {
				soilRow(level, base, crop, row, 1);
				BlockPos soil = base.offset(0, -1, row);
				ItemStack stack = new ItemStack(crop.planter());
				player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
				BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(soil).add(0, 0.5, 0), Direction.UP, soil, false);
				player.gameMode.useItemOn(player, level, stack, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
				BlockState placed = level.getBlockState(soil.above());
				if (!placed.is(crop.block())) {
					return name(crop) + ": al usar " + crop.planter() + " sobre " + crop.soil() + " quedó " + placed;
				}
				// Y no se puede plantar en el suelo equivocado.
				BlockState wrong = crop.block().defaultBlockState();
				Block other = crop.soil() == Blocks.FARMLAND ? Blocks.STONE : Blocks.SAND;
				level.setBlockAndUpdate(soil, other.defaultBlockState());
				if (wrong.canSurvive(level, soil.above())) {
					return name(crop) + " sobreviviría sobre " + other;
				}
				level.setBlockAndUpdate(soil.above(), Blocks.AIR.defaultBlockState());
				row++;
			}
			return null;
		});
		check(error);
		System.out.println("[cosecha-test] plantar: OK");
	}

	// ---- Crecimiento natural ----

	private void growthTest(ClientGameTestContext context, TestServerContext server, BlockPos base) {
		server.runOnServer(s -> {
			ServerLevel level = level(s);
			int row = 0;
			for (Crop crop : crops()) {
				soilRow(level, base, crop, row, 4);
				for (int x = 0; x < 4; x++) {
					level.setBlockAndUpdate(base.offset(x, 0, row), crop.block().defaultBlockState());
				}
				row += 2;
			}
		});
		server.runCommand("gamerule random_tick_speed 300");
		boolean allGrew = false;
		for (int i = 0; i < 60 && !allGrew; i++) {
			context.waitTicks(20);
			allGrew = server.computeOnServer(s -> {
				ServerLevel level = level(s);
				int row = 0;
				for (Crop crop : crops()) {
					boolean any = false;
					for (int x = 0; x < 4; x++) {
						any |= age(level.getBlockState(base.offset(x, 0, row))) >= crop.maxAge();
					}
					if (!any) {
						return false;
					}
					row += 2;
				}
				return true;
			});
		}
		server.runCommand("gamerule random_tick_speed 3");
		if (!allGrew) {
			throw new AssertionError("Algún cultivo no llegó a madurar en 60 s con random_tick_speed 300");
		}
		System.out.println("[cosecha-test] crecimiento: OK");
	}

	private static int age(BlockState state) {
		if (state.getBlock() instanceof CropBlock c) {
			return c.getAge(state);
		}
		if (state.hasProperty(StrawberryBushBlock.AGE)) {
			return state.getValue(StrawberryBushBlock.AGE);
		}
		return -1;
	}

	// ---- Polvo de hueso ----

	private void bonemealTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			int row = 10;
			for (Crop crop : crops()) {
				soilRow(level, base, crop, row, 1);
				BlockPos pos = base.offset(0, 0, row);
				level.setBlockAndUpdate(pos, crop.block().defaultBlockState());
				int uses = 0;
				while (age(level.getBlockState(pos)) < crop.maxAge() && uses < 20) {
					net.minecraft.world.item.BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos);
					uses++;
				}
				if (age(level.getBlockState(pos)) < crop.maxAge()) {
					return name(crop) + " no maduró con 20 polvos de hueso";
				}
				if (net.minecraft.world.item.BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos)) {
					return name(crop) + " maduro aún acepta polvo de hueso";
				}
				System.out.println("[cosecha-test] " + name(crop) + ": maduro con " + uses + " polvos de hueso");
				row++;
			}
			return null;
		});
		check(error);
		System.out.println("[cosecha-test] polvo de hueso: OK");
	}

	// ---- Lo que sueltan ----

	private void dropsTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			BlockPos pos = base.offset(6, 0, -6);
			level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
			StringBuilder err = new StringBuilder();
			// Rangos esperados al romperlo maduro: {ítem, mín, máx} (fortuna 0).
			expect(err, level, pos, ((CropBlock) ModBlocks.TOMATO_CROP).getStateForAge(7), ModItems.TOMATO, 1, 3, ModItems.TOMATO_SEEDS, 0, 2);
			expect(err, level, pos, ((CropBlock) ModBlocks.TOMATO_CROP).getStateForAge(3), ModItems.TOMATO_SEEDS, 1, 1, ModItems.TOMATO, 0, 0);
			expect(err, level, pos, ((CropBlock) ModBlocks.ONION_CROP).getStateForAge(3), ModItems.ONION, 1, 3, null, 0, 0);
			expect(err, level, pos, ((CropBlock) ModBlocks.ONION_CROP).getStateForAge(1), ModItems.ONION, 1, 1, null, 0, 0);
			expect(err, level, pos, ((CropBlock) ModBlocks.LETTUCE_CROP).getStateForAge(3), ModItems.LETTUCE, 1, 1, ModItems.LETTUCE_SEEDS, 0, 2);
			expect(err, level, pos, ((CropBlock) ModBlocks.LETTUCE_CROP).getStateForAge(0), ModItems.LETTUCE_SEEDS, 1, 1, ModItems.LETTUCE, 0, 0);
			level.setBlockAndUpdate(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState());
			BlockState bush = ModBlocks.STRAWBERRY_BUSH.defaultBlockState();
			expect(err, level, pos, bush.setValue(StrawberryBushBlock.AGE, 3), ModItems.STRAWBERRY, 1, 3, null, 0, 0);
			expect(err, level, pos, bush.setValue(StrawberryBushBlock.AGE, 0), ModItems.STRAWBERRY, 0, 0, null, 0, 0);
			return err.isEmpty() ? null : err.toString();
		});
		check(error);
		System.out.println("[cosecha-test] drops: OK");
	}

	/** Rompe (calcula el loot de) {@code state} 40 veces y comprueba que las cantidades caen en los rangos. */
	private static void expect(StringBuilder err, ServerLevel level, BlockPos pos, BlockState state, Item a, int aMin, int aMax,
			Item b, int bMin, int bMax) {
		level.setBlockAndUpdate(pos, state);
		int aLow = Integer.MAX_VALUE, aHigh = 0, bLow = Integer.MAX_VALUE, bHigh = 0;
		for (int i = 0; i < 40; i++) {
			int na = 0, nb = 0;
			for (ItemStack stack : Block.getDrops(state, level, pos, null)) {
				if (stack.isEmpty()) {
					continue; // un "0–2" que salió 0: el juego no suelta nada
				}
				if (stack.is(a)) {
					na += stack.getCount();
				} else if (b != null && stack.is(b)) {
					nb += stack.getCount();
				} else {
					err.append(state).append(" suelta algo inesperado: ").append(stack).append("; ");
				}
			}
			aLow = Math.min(aLow, na);
			aHigh = Math.max(aHigh, na);
			bLow = Math.min(bLow, nb);
			bHigh = Math.max(bHigh, nb);
		}
		if (aLow < aMin || aHigh > aMax) {
			err.append(state).append(": ").append(a).append(" entre ").append(aLow).append(" y ").append(aHigh)
					.append(" (esperado ").append(aMin).append("–").append(aMax).append("); ");
		}
		if (b != null && (bLow < bMin || bHigh > bMax)) {
			err.append(state).append(": ").append(b).append(" entre ").append(bLow).append(" y ").append(bHigh)
					.append(" (esperado ").append(bMin).append("–").append(bMax).append("); ");
		}
		System.out.println("[cosecha-test] " + state + " -> " + a + " " + aLow + "–" + aHigh
				+ (b != null ? ", " + b + " " + bLow + "–" + bHigh : ""));
		level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}

	// ---- Cosechar fresas con clic derecho ----

	private void strawberryHarvestTest(ClientGameTestContext context, TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			ServerPlayer player = player(s);
			BlockPos pos = base.offset(8, 0, -6);
			level.setBlockAndUpdate(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState());
			level.setBlockAndUpdate(pos, ModBlocks.STRAWBERRY_BUSH.defaultBlockState().setValue(StrawberryBushBlock.AGE, 3));
			player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
			level.getBlockState(pos).useWithoutItem(level, player, hit);
			BlockState after = level.getBlockState(pos);
			if (!after.is(ModBlocks.STRAWBERRY_BUSH) || after.getValue(StrawberryBushBlock.AGE) != 1) {
				return "Tras cosechar, el arbusto quedó " + after + " (esperado etapa 1)";
			}
			int berries = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
					new net.minecraft.world.phys.AABB(pos).inflate(2)).stream()
					.filter(e -> e.getItem().is(ModItems.STRAWBERRY)).mapToInt(e -> e.getItem().getCount()).sum();
			if (berries < 1 || berries > 3) {
				return "Cosechar el arbusto maduro soltó " + berries + " fresas (esperado 1–3)";
			}
			// Pasar por el arbusto no hace daño.
			player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
			level.setBlockAndUpdate(pos, ModBlocks.STRAWBERRY_BUSH.defaultBlockState().setValue(StrawberryBushBlock.AGE, 3));
			player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			return null;
		});
		check(error);
		float healthBefore = server.computeOnServer(s -> player(s).getHealth());
		for (int i = 0; i < 20; i++) {
			int step = i;
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				p.teleportTo(p.getX() + (step % 2 == 0 ? 0.3 : -0.3), p.getY(), p.getZ());
			});
			context.waitTicks(1);
		}
		float healthAfter = server.computeOnServer(s -> player(s).getHealth());
		server.runCommand("gamemode creative @a");
		if (healthAfter < healthBefore) {
			throw new AssertionError("El arbusto de fresas hizo daño: " + healthBefore + " -> " + healthAfter);
		}
		server.runCommand("kill @e[type=item]");
		System.out.println("[cosecha-test] cosecha de fresas: OK");
	}

	// ---- Compostaje ----

	private void compostTest(TestServerContext server, BlockPos base) {
		String error = server.computeOnServer(s -> {
			ServerLevel level = level(s);
			BlockPos pos = base.offset(10, 0, -6);
			List<String> out = new ArrayList<>();
			for (Item item : ModItems.all()) {
				if (!item.components().has(DataComponents.COMPOSTABLE)) {
					out.add(item + " no es compostable");
					continue;
				}
				level.setBlockAndUpdate(pos, Blocks.COMPOSTER.defaultBlockState());
				BlockState state = level.getBlockState(pos);
				for (int i = 0; i < 30 && state.getValue(ComposterBlock.LEVEL) == 0; i++) {
					state = ComposterBlock.insertItem(null, state, level, new ItemStack(item), pos);
				}
				if (state.getValue(ComposterBlock.LEVEL) == 0) {
					out.add(item + " no subió el compostador en 30 intentos");
				}
			}
			return out.isEmpty() ? null : String.join("; ", out);
		});
		check(error);
		System.out.println("[cosecha-test] compostaje: OK");
	}

	// ---- Capturas ----

	private void screenshots(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos base) {
		TestServerContext server = singleplayer.getServer();
		platform(server, base);
		server.runOnServer(s -> {
			ServerLevel level = level(s);
			int row = 0;
			for (Crop crop : crops()) {
				soilRow(level, base, crop, row, crop.maxAge() + 1);
				for (int a = 0; a <= crop.maxAge(); a++) {
					BlockState state = crop.block() instanceof CropBlock c ? c.getStateForAge(a)
							: crop.block().defaultBlockState().setValue(StrawberryBushBlock.AGE, a);
					level.setBlockAndUpdate(base.offset(a, 0, row), state);
				}
				row += 2;
			}
		});
		server.runCommand("gamemode spectator @a");
		look(singleplayer, base, 3.5, 3.5, -4, 3.5, 0, 3);
		context.waitTicks(40);
		context.takeScreenshot("cosecha-etapas");
		look(singleplayer, base, 3.5, 1.6, -1.8, 3.5, 0.4, 0.5);
		context.waitTicks(20);
		context.takeScreenshot("cosecha-etapas-cerca");
		look(singleplayer, base, 3.5, 1.6, 4.2, 3.5, 0.4, 6.5);
		context.waitTicks(20);
		context.takeScreenshot("cosecha-etapas-cerca-2");
		// Ítems en el inventario creativo (pestaña del mod).
		server.runCommand("gamemode creative @a");
		server.runOnServer(s -> {
			ServerPlayer p = player(s);
			int slot = 0;
			for (Item item : ModItems.all()) {
				p.getInventory().setItem(slot++, new ItemStack(item, 16));
			}
		});
		context.waitTicks(10);
		context.takeScreenshot("cosecha-hotbar");
	}

	private static void look(TestSingleplayerContext singleplayer, BlockPos base, double dx, double dy, double dz, double tx, double ty, double tz) {
		singleplayer.getServer().runOnServer(s -> {
			ServerPlayer player = player(s);
			player.teleportTo(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
			player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(base.getX() + tx, base.getY() + ty, base.getZ() + tz));
			player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
		});
	}

	private static String name(Crop crop) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(crop.block()).getPath();
	}

	private static void check(String error) {
		if (error != null) {
			throw new AssertionError(error);
		}
	}

}
