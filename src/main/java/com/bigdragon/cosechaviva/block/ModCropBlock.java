package com.bigdragon.cosechaviva.block;

import java.util.function.Supplier;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Cultivo de 8 etapas (0–7) como el trigo. Solo cambia qué ítem se recoge con el clic central (la semilla o, en los
 * que se plantan directamente, la propia cosecha). Se pasa como {@link Supplier} porque el ítem se registra después
 * que el bloque.
 */
public class ModCropBlock extends CropBlock {
	private final Supplier<? extends ItemLike> seed;

	public ModCropBlock(Supplier<? extends ItemLike> seed, BlockBehaviour.Properties properties) {
		super(properties);
		this.seed = seed;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seed.get();
	}
}
