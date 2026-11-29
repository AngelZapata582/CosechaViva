package com.bigdragon.cosechaviva.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import com.bigdragon.cosechaviva.CosechaViva;

/**
 * Comercios (sistema de datos de 26.3: {@code villager_trade} + tag + {@code trade_set}). Los JSON los escribe el
 * datagen con {@link #bootstrapTrades} y {@link #bootstrapTradeSets}.
 * <ul>
 * <li>Granjero aprendiz: el conjunto {@link #FARMER_SEEDS} (2 semillas al azar del mod), que añade
 * {@code mixin/VillagerTradesMixin} además de los comercios vanilla de ese nivel.</li>
 * <li>Comerciante errante: fresas y granos de maíz entran en el tag vanilla
 * {@code minecraft:wandering_trader/common} (ver ModTagProviders).</li>
 * </ul>
 */
public final class ModTrades {
	/** Qué vende el granjero: {semilla, cuántas por 1 esmeralda}. */
	private record Offer(String name, Item item, int count) {
	}

	public static final TagKey<VillagerTrade> FARMER_SEEDS_TAG = TagKey.create(Registries.VILLAGER_TRADE, CosechaViva.id("farmer/level_2_seeds"));
	public static final ResourceKey<TradeSet> FARMER_SEEDS = ResourceKey.create(Registries.TRADE_SET, CosechaViva.id("farmer/level_2_seeds"));
	/** Cuántas ofertas de semillas añade el granjero al llegar a aprendiz. */
	public static final int FARMER_SEED_OFFERS = 2;

	private ModTrades() {
	}

	private static List<Offer> farmerOffers() {
		return List.of(
				new Offer("tomato_seeds", ModItems.TOMATO_SEEDS, 8),
				new Offer("lettuce_seeds", ModItems.LETTUCE_SEEDS, 8),
				new Offer("corn_kernels", ModItems.CORN_KERNELS, 8),
				new Offer("chili_seeds", ModItems.CHILI_SEEDS, 8),
				new Offer("rice_seeds", ModItems.RICE_SEEDS, 8),
				new Offer("onion", ModItems.ONION, 6),
				new Offer("beans", ModItems.BEANS, 8));
	}

	private static List<Offer> wanderingOffers() {
		return List.of(
				new Offer("strawberry", ModItems.STRAWBERRY, 4),
				new Offer("corn_kernels", ModItems.CORN_KERNELS, 6));
	}

	public static ResourceKey<VillagerTrade> farmerKey(String name) {
		return ResourceKey.create(Registries.VILLAGER_TRADE, CosechaViva.id("farmer/2/emerald_" + name));
	}

	public static ResourceKey<VillagerTrade> wanderingKey(String name) {
		return ResourceKey.create(Registries.VILLAGER_TRADE, CosechaViva.id("wandering_trader/emerald_" + name));
	}

	public static List<ResourceKey<VillagerTrade>> farmerTradeKeys() {
		List<ResourceKey<VillagerTrade>> out = new ArrayList<>();
		farmerOffers().forEach(o -> out.add(farmerKey(o.name())));
		return out;
	}

	public static List<ResourceKey<VillagerTrade>> wanderingTradeKeys() {
		List<ResourceKey<VillagerTrade>> out = new ArrayList<>();
		wanderingOffers().forEach(o -> out.add(wanderingKey(o.name())));
		return out;
	}

	// ---- Datagen ----

	public static void bootstrapTrades(BootstrapContext<VillagerTrade> context) {
		// Como las semillas vanilla del errante y los comercios de nivel 2 del granjero (16 usos, 5 de experiencia).
		for (Offer o : farmerOffers()) {
			context.register(farmerKey(o.name()), VillagerTrade.builder(new TradeCost(Items.EMERALD, 1),
					new ItemStackTemplate(o.item(), o.count()), 16, 5, 0.05F).build());
		}
		for (Offer o : wanderingOffers()) {
			context.register(wanderingKey(o.name()), VillagerTrade.builder(new TradeCost(Items.EMERALD, 1),
					new ItemStackTemplate(o.item(), o.count()), 12, 1, 0.05F).build());
		}
	}

	public static void bootstrapTradeSets(BootstrapContext<TradeSet> context) {
		HolderGetter<VillagerTrade> trades = context.lookup(Registries.VILLAGER_TRADE);
		context.register(FARMER_SEEDS, new TradeSet(trades.getOrThrow(FARMER_SEEDS_TAG), ContextIntProviders.exactly(FARMER_SEED_OFFERS), false,
				Optional.of(FARMER_SEEDS.identifier())));
	}
}
