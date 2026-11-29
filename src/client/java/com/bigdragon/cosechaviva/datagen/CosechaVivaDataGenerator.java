package com.bigdragon.cosechaviva.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;

import com.bigdragon.cosechaviva.registry.ModTrades;
import com.bigdragon.cosechaviva.registry.ModWorldgen;

/** {@code ./gradlew runDatagen}: escribe en {@code src/main/generated}. No editar esos JSON a mano. */
public class CosechaVivaDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModBlockLootProvider::new);
		pack.addProvider(ModTagProviders.Blocks::new);
		pack.addProvider(ModTagProviders.Items::new);
		pack.addProvider(ModTagProviders.Trades::new);
		pack.addProvider(ModLanguageProvider.Spanish::new);
		pack.addProvider(ModLanguageProvider.English::new);
		pack.addProvider(WorldgenProvider::new);
		pack.addProvider(ModRecipeProvider::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.FEATURE, ModWorldgen::bootstrapFeatures);
		registryBuilder.add(Registries.PLACED_FEATURE, ModWorldgen::bootstrapPlaced);
		registryBuilder.add(Registries.VILLAGER_TRADE, ModTrades::bootstrapTrades);
		registryBuilder.add(Registries.TRADE_SET, ModTrades::bootstrapTradeSets);
	}

	/** Registros de datos: features y placed features (ModWorldgen) y comercios (ModTrades). */
	public static class WorldgenProvider extends FabricDynamicRegistryProvider {
		public WorldgenProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void configure(HolderLookup.Provider registries, Entries entries) {
			entries.addAll(registries.lookupOrThrow(Registries.FEATURE));
			entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE));
			entries.addAll(registries.lookupOrThrow(Registries.VILLAGER_TRADE));
			entries.addAll(registries.lookupOrThrow(Registries.TRADE_SET));
		}

		@Override
		public String getName() {
			return "Cosecha Viva dynamic registries";
		}
	}
}
