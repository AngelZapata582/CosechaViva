package com.bigdragon.cosechaviva.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import com.bigdragon.cosechaviva.registry.ModTrades;

/**
 * El granjero, al llegar a aprendiz (nivel 2), suma 2 ofertas de semillas del mod a las vanilla de ese nivel.
 * <p>
 * Por qué un mixin: en 26.3 cada nivel de cada profesión tiene un único {@code trade_set} fijado en el código
 * ({@code VillagerProfession}), y Fabric API 0.165 no tiene API de comercios. Con solo datos, añadir las semillas al
 * tag vanilla las mezclaría con los comercios vanilla y podrían salir 0 o desplazarlos.
 */
@Mixin(Villager.class)
public abstract class VillagerTradesMixin {
	@Inject(method = "updateTrades", at = @At("TAIL"))
	private void cosechaviva$addSeedTrades(ServerLevel level, CallbackInfo ci) {
		Villager villager = (Villager) (Object) this;
		VillagerData data = villager.getVillagerData();
		if (data.profession().is(VillagerProfession.FARMER) && data.level() == 2) {
			((AbstractVillagerInvoker) villager).cosechaviva$addOffersFromTradeSet(level, villager.getOffers(), ModTrades.FARMER_SEEDS);
		}
	}
}
