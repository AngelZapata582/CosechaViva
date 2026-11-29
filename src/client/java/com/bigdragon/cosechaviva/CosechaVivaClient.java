package com.bigdragon.cosechaviva;

import net.fabricmc.api.ClientModInitializer;

/**
 * Cliente. En 26.3 no hace falta registrar capas de render (cutout) para los cultivos: el juego elige la capa de cada
 * bloque según la transparencia de sus texturas ({@code ChunkSectionLayer.byTransparency}).
 */
public class CosechaVivaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
	}
}
