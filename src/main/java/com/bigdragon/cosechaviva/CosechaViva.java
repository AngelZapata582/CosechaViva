package com.bigdragon.cosechaviva;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

import com.bigdragon.cosechaviva.registry.ModBlocks;
import com.bigdragon.cosechaviva.registry.ModCreativeTabs;
import com.bigdragon.cosechaviva.registry.ModItems;
import com.bigdragon.cosechaviva.registry.ModRecipes;
import com.bigdragon.cosechaviva.registry.ModWorldgen;
import com.bigdragon.cosechaviva.event.LootModifiers;

public class CosechaViva implements ModInitializer {
	public static final String MOD_ID = "cosechaviva";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();
		ModCreativeTabs.init();
		ModRecipes.init();
		ModWorldgen.init();
		LootModifiers.init();
	}
}
