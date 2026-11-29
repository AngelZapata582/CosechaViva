package com.bigdragon.cosechaviva.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/** {@code ./gradlew runDatagen}: escribe en {@code src/main/generated}. No editar esos JSON a mano. */
public class CosechaVivaDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModBlockLootProvider::new);
		pack.addProvider(ModTagProviders.Blocks::new);
		pack.addProvider(ModLanguageProvider.Spanish::new);
		pack.addProvider(ModLanguageProvider.English::new);
	}
}
